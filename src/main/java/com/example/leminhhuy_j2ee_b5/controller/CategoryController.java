package com.example.leminhhuy_j2ee_b5.controller;

import com.example.leminhhuy_j2ee_b5.model.Category;
import com.example.leminhhuy_j2ee_b5.service.CategoryService;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/categories")
@PreAuthorize("hasRole('ADMIN')")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public String listCategories(Model model, Principal principal) {
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("username", principal != null ? principal.getName() : "anonymous");
        return "categories/list";
    }

    @GetMapping("/add")
    public String showCreateForm(Model model, Principal principal) {
        model.addAttribute("category", new Category());
        model.addAttribute("username", principal != null ? principal.getName() : "anonymous");
        return "categories/form";
    }

    @PostMapping("/add")
    public String createCategory(@Valid @ModelAttribute("category") Category category,
                                 BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "categories/form";
        }
        categoryService.save(category);
        return "redirect:/categories";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable String id, Model model, Principal principal) {
        Category category = categoryService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid category Id:" + id));
        model.addAttribute("category", category);
        model.addAttribute("username", principal != null ? principal.getName() : "anonymous");
        return "categories/form";
    }

    @PostMapping("/update/{id}")
    public String updateCategory(@PathVariable String id,
                                 @Valid @ModelAttribute("category") Category category,
                                 BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "categories/form";
        }
        category.setId(id);
        categoryService.save(category);
        return "redirect:/categories";
    }

    @GetMapping("/delete/{id}")
    public String deleteCategory(@PathVariable String id) {
        categoryService.deleteById(id);
        return "redirect:/categories";
    }
}


