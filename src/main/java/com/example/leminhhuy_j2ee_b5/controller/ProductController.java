package com.example.leminhhuy_j2ee_b5.controller;

import com.example.leminhhuy_j2ee_b5.model.Category;
import com.example.leminhhuy_j2ee_b5.model.Product;
import com.example.leminhhuy_j2ee_b5.service.CategoryService;
import com.example.leminhhuy_j2ee_b5.service.ProductService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.HashMap;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;

    public ProductController(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String listProducts(@RequestParam(value = "keyword", required = false) String keyword,
                               @RequestParam(value = "categoryId", required = false) String categoryId,
                               @RequestParam(value = "page", defaultValue = "0") int page,
                               @RequestParam(value = "sort", defaultValue = "asc") String sort,
                               Model model,
                               Principal principal) {
        int pageSize = 5;
        Page<Product> productPage = productService.searchAndPaginate(keyword, categoryId, page, pageSize, sort);

        model.addAttribute("products", productPage.getContent());
        model.addAttribute("page", productPage);
        model.addAttribute("keyword", keyword);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("categories", categoryService.findAll());
        Map<String, String> categoryNames = new HashMap<>();
        for (Category c : categoryService.findAll()) {
            categoryNames.put(c.getId(), c.getName());
        }
        model.addAttribute("categoryNames", categoryNames);
        model.addAttribute("sort", sort);
        model.addAttribute("username", principal != null ? principal.getName() : "anonymous");
        return "products/list";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/add")
    public String showCreateForm(Model model, Principal principal) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("username", principal != null ? principal.getName() : "anonymous");
        return "products/form";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/add")
    public String createProduct(@Valid @ModelAttribute("product") Product product,
                                BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "products/form";
        }
        productService.save(product);
        return "redirect:/products";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable String id, Model model, Principal principal) {
        Product product = productService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Invalid product Id:" + id));
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("username", principal != null ? principal.getName() : "anonymous");
        return "products/form";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/update/{id}")
    public String updateProduct(@PathVariable String id,
                                @Valid @ModelAttribute("product") Product product,
                                BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "products/form";
        }
        product.setId(id);
        productService.save(product);
        return "redirect:/products";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/delete/{id}")
    public String deleteProduct(@PathVariable String id) {
        productService.deleteById(id);
        return "redirect:/products";
    }
}


