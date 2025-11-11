package com.example.store.controller;

import com.example.store.entity.Author;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthorController {

    @GetMapping("/api/author")
    public Author getAuthor() {
        Author author = new Author();
        author.setFullName("Петроченко Платон Антонович");
        author.setUniversity("Финансовый Университет При Правительстве РФ");
        author.setGroup("ТРПО23-4");
        author.setEmail("237504@edu.fa.ru");
        author.setTelegram("https://t.me/iplatoxa");
        author.setTechnologies("Java 21, Spring Boot 3, PostgreSQL, Thymeleaf, Bootstrap 5, Flyway, RestAPI");
        author.setDates("20.03.2024 – 25.05.2024");
        return author;
    }
}