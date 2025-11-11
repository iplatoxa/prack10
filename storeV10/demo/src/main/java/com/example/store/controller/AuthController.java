package com.example.store.controller; // Исправлен пакет

import com.example.store.entity.User;
import com.example.store.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    private final UserRepository userRepo;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepo, PasswordEncoder passwordEncoder) {
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/home")
    public String home() {
        return "home";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String processRegistration(User user) {
        if (userRepo.findByUsername(user.getUsername()).isPresent()) {
            return "redirect:/register?error";
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole(User.Role.ROLE_USER);
        userRepo.save(user);
        return "redirect:/login?registered";
    }

    @GetMapping("/login")
    public String login(
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "registered", required = false) String registered,
            Model model
    ) {
        if (error != null) model.addAttribute("error", "Неверные учетные данные");
        if (registered != null) model.addAttribute("success", "Регистрация успешна!");
        return "login";
    }


    @PostConstruct
    public void initAdminAndManager() {
        createUserIfNotExists("admin", "admin", User.Role.ROLE_ADMIN);
        createUserIfNotExists("manager", "manager", User.Role.ROLE_MANAGER);
    }

    private void createUserIfNotExists(String username, String password, User.Role role) {
        if (userRepo.findByUsername(username).isEmpty()) {
            User user = new User();
            user.setUsername(username);
            user.setPassword(passwordEncoder.encode(password));
            user.setRole(role);
            userRepo.save(user);
            System.out.println("Создан пользователь: " + username + "/" + password + " (роль: " + role + ")");
        }
    }

    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied";
    }
}