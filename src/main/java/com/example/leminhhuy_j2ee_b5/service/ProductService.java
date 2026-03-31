package com.example.leminhhuy_j2ee_b5.service;

import com.example.leminhhuy_j2ee_b5.model.Product;
import com.example.leminhhuy_j2ee_b5.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public Optional<Product> findById(String id) {
        return productRepository.findById(id);
    }

    public Product save(Product product) {
        return productRepository.save(product);
    }

    public void deleteById(String id) {
        productRepository.deleteById(id);
    }

    public Page<Product> searchAndPaginate(String keyword, String categoryId, int page, int size, String sortDir) {
        Sort sort = Sort.by("price");
        if ("desc".equalsIgnoreCase(sortDir)) {
            sort = sort.descending();
        } else {
            sort = sort.ascending();
        }

        Pageable pageable = PageRequest.of(page, size, sort);

        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        boolean hasCategory = categoryId != null && !categoryId.trim().isEmpty();

        if (!hasKeyword && !hasCategory) {
            return productRepository.findAll(pageable);
        }

        String trimmedKeyword = hasKeyword ? keyword.trim() : null;

        if (!hasKeyword) {
            return productRepository.findByCategoryId(categoryId, pageable);
        }

        if (!hasCategory) {
            return productRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                    trimmedKeyword,
                    trimmedKeyword,
                    pageable
            );
        }

        return productRepository
                .findByCategoryIdAndNameContainingIgnoreCaseOrCategoryIdAndDescriptionContainingIgnoreCase(
                        categoryId,
                        trimmedKeyword,
                        categoryId,
                        trimmedKeyword,
                        pageable
                );
    }
}


