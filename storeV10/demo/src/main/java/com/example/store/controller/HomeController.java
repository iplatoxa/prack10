package com.example.store.controller;

import com.example.store.repository.CategoryRepository;
import com.example.store.entity.Product;
import com.example.store.repository.ProductRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
public class HomeController {
    private final ProductRepository productRepo;
    private final CategoryRepository categoryRepo;

    public HomeController(ProductRepository productRepo, CategoryRepository categoryRepo) {
        this.productRepo = productRepo;
        this.categoryRepo = categoryRepo;
    }



    @GetMapping("/product/{id}")
    public String productDetails(@PathVariable Long id, Model model) {
        Product product = productRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Товар не найден"));
        model.addAttribute("product", product);
        return "product-details";
    }

    @GetMapping("/")
    public String home(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String searchQuery,
            Model model
    ) {
        List<Product> products;

        // Фильтрация товаров
        if (searchQuery != null && !searchQuery.isEmpty()) {
            products = productRepo.searchProducts(searchQuery);
        } else if (categoryId != null && categoryId > 0) {
            products = productRepo.findByCategoryId(categoryId);
        } else {
            products = productRepo.findAll();
        }

        // Сбор статистики по категориям
        List<Map<String, Object>> stats = categoryRepo.getCategoryStats()
                .stream()
                .map(arr -> Map.of(
                        "name", arr[0],
                        "count", arr[1]
                ))
                .collect(Collectors.toList());

        // Передача данных в шаблон
        model.addAttribute("products", products);
        model.addAttribute("categories", categoryRepo.findAll());
        model.addAttribute("categoryStats", stats);

        return "home";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/search")
    public String searchProducts(@RequestParam String query, Model model) {
        model.addAttribute("products", productRepo.searchProducts(query));
        return "fragments/product-list :: productList";
    }
}