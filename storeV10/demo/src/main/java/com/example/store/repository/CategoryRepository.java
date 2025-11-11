package com.example.store.repository;

import com.example.store.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    @Query("SELECT c.name AS name, COUNT(p.id) AS count " +
            "FROM Category c LEFT JOIN Product p ON c.id = p.category.id " +
            "GROUP BY c.name")
    List<Object[]> getCategoryStats();
}