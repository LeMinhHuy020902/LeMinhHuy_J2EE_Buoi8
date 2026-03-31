package com.example.leminhhuy_j2ee_b5.service;

import com.example.leminhhuy_j2ee_b5.model.Category;
import com.example.leminhhuy_j2ee_b5.repository.CategoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

@Component
public class CategoryDataInitializer implements CommandLineRunner {

    private final CategoryRepository categoryRepository;

    public CategoryDataInitializer(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public void run(String... args) {
        if (categoryRepository.count() == 0) {
            List<Category> defaults = Arrays.asList(
                    new Category("Điện thoại"),
                    new Category("Laptop"),
                    new Category("Phụ kiện")
            );
            categoryRepository.saveAll(defaults);
        }
    }
}


