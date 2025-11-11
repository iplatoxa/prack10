package com.example.store.controller;

import com.example.store.entity.*;
import com.example.store.repository.AttributeRepository;
import com.example.store.repository.CategoryRepository;
import com.example.store.repository.ProductAttributeRepository;
import com.example.store.repository.ProductRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final ProductRepository productRepo;
    private final CategoryRepository categoryRepo;
    private final AttributeRepository attributeRepo;
    private final ProductAttributeRepository productAttributeRepo;

    public AdminController(ProductRepository productRepo,
                           CategoryRepository categoryRepo,
                           AttributeRepository attributeRepo,
                           ProductAttributeRepository productAttributeRepo) {
        this.productRepo = productRepo;
        this.categoryRepo = categoryRepo;
        this.attributeRepo = attributeRepo;
        this.productAttributeRepo = productAttributeRepo;
    }

    @GetMapping("/products")
    public String products(Model model) {
        model.addAttribute("products", productRepo.findAll());
        return "admin/products";
    }

    @GetMapping("/products/add")
    public String showAddProductForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryRepo.findAll());
        return "admin/add-product";
    }

    @PostMapping("/products/add")
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public String addProduct(
            @ModelAttribute Product product,
            @RequestParam Long categoryId,
            @RequestParam String imageUrl,
            @RequestParam List<String> attributeNames,
            @RequestParam List<String> attributeValues) {

        // Фильтрация характеристик
        List<String> filteredNames = filterAttributes(attributeNames);
        List<String> filteredValues = filterAttributes(attributeValues);

        if (filteredNames.size() != filteredValues.size()) {
            throw new IllegalArgumentException("Количество характеристик не совпадает");
        }

        // Получение категории
        Category category = categoryRepo.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Категория не найдена"));

        // Установка параметров товара
        product.setCategory(category);
        product.setImageUrl(imageUrl); // Сохранение URL изображения

        // Сохранение товара и характеристик
        Product savedProduct = productRepo.save(product);
        saveAttributes(savedProduct, filteredNames, filteredValues);

        return "redirect:/admin/products";
    }


    @GetMapping("/products/delete/{id}")
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteProduct(@PathVariable Long id) {
        productAttributeRepo.deleteByProductId(id);
        productRepo.deleteById(id);
        return "redirect:/admin/products";
    }

    @GetMapping("/products/edit/{id}")
    public String showEditProductForm(@PathVariable Long id, Model model) {
        Product product = productRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Товар не найден"));

        model.addAttribute("product", product);
        model.addAttribute("categories", categoryRepo.findAll());
        return "admin/edit-product";
    }

    @PostMapping("/upload-image")
    public String uploadImage(
            @RequestParam("file") MultipartFile file,
            RedirectAttributes redirectAttributes
    ) {
        if (file.isEmpty()) {
            redirectAttributes.addAttribute("error", "empty");
            return "redirect:/admin/products";
        }

        try {
            Path uploadDir = Paths.get("uploads");
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            // Генерируем уникальное имя файла
            String fileName = StringUtils.cleanPath(file.getOriginalFilename());
            Path filePath = uploadDir.resolve(fileName);
            Files.write(filePath, file.getBytes());

            // Формируем ссылку для отображения
            String imageUrl = "http://localhost:8080/uploads/" + fileName;
            redirectAttributes.addAttribute("success", fileName);

        } catch (IOException e) {
            redirectAttributes.addAttribute("error", "io");
        }

        return "redirect:/admin/products";
    }


    @PostMapping("/products/edit/{id}")
    @Transactional
    public String updateProduct(
            @PathVariable Long id,
            @ModelAttribute Product product,
            @RequestParam Long categoryId,
            @RequestParam String imageUrl,
            @RequestParam List<String> attributeNames,
            @RequestParam List<String> attributeValues) {

        // Фильтрация характеристик
        List<String> filteredNames = filterAttributes(attributeNames);
        List<String> filteredValues = filterAttributes(attributeValues);

        if (filteredNames.size() != filteredValues.size()) {
            throw new IllegalArgumentException("Количество характеристик не совпадает");
        }

        // Получение категории
        Category category = categoryRepo.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Категория не найдена"));

        // Установка параметров товара
        product.setId(id);
        product.setCategory(category);
        product.setImageUrl(imageUrl); // Обновление URL изображения

        // Обновление товара и характеристик
        Product updatedProduct = productRepo.save(product);
        productAttributeRepo.deleteByProductId(id);
        saveAttributes(updatedProduct, filteredNames, filteredValues);

        return "redirect:/admin/products";
    }

    private void saveAttributes(Product product, List<String> names, List<String> values) {
        for (int i = 0; i < names.size(); i++) {
            String name = names.get(i);
            String value = values.get(i);

            Attribute attribute = attributeRepo.findByName(name)
                    .orElseGet(() -> {
                        Attribute newAttr = new Attribute();
                        newAttr.setName(name);
                        return attributeRepo.save(newAttr);
                    });

            ProductAttributeId paId = new ProductAttributeId(
                    product.getId(),
                    attribute.getId()
            );

            ProductAttribute pa = new ProductAttribute();
            pa.setId(paId);
            pa.setProduct(product);
            pa.setAttribute(attribute);
            pa.setValue(value);

            productAttributeRepo.save(pa);
        }
    }

    private List<String> filterAttributes(List<String> attributes) {
        return attributes.stream()
                .map(String::trim)
                .filter(attr -> !attr.isEmpty())
                .collect(Collectors.toList());
    }
}