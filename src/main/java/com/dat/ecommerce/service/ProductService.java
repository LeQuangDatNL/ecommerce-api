package com.dat.ecommerce.service;

import com.dat.ecommerce.entity.Product;
import com.dat.ecommerce.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    @Autowired
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
    }

    public List<Product> getProductsByCategory(Long categoryId) {
        return productRepository.findByCategoryId(categoryId);
    }

    /**
     * Search products by name (LIKE query, case-insensitive)
     * Example: searchByName("iphone") → [iPhone 13, iPhone 15, ...]
     */
    public List<Product> searchByName(String name) {
        if (name == null || name.trim().isEmpty()) {
            return getAllProducts();
        }
        return productRepository.findByNameContainingIgnoreCase(name.trim());
    }

    /**
     * Search products by name AND category
     * Example: searchByNameAndCategory("iphone", 1) → [iPhone products in category 1]
     */
    public List<Product> searchByNameAndCategory(String name, Long categoryId) {
        if (name == null || name.trim().isEmpty()) {
            return getProductsByCategory(categoryId);
        }
        return productRepository.searchByNameAndCategory(name.trim(), categoryId);
    }

    /**
     * Search products by name OR category (flexible search)
     * Example: searchByNameOrCategory("iphone", 2) → [All iPhones + All category 2 products]
     */
    public List<Product> searchByNameOrCategory(String name, Long categoryId) {
        if (name == null || name.trim().isEmpty()) {
            return getProductsByCategory(categoryId);
        }
        return productRepository.searchByNameOrCategory(name.trim(), categoryId);
    }

    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    public Product updateProduct(Long id, Product update) {
        Product existing = getProductById(id);
        if (update.getName() != null) {
            existing.setName(update.getName());
        }
        if (update.getDescription() != null) {
            existing.setDescription(update.getDescription());
        }
        if (update.getPrice() != null) {
            existing.setPrice(update.getPrice());
        }
        if (update.getStock() != null) {
            existing.setStock(update.getStock());
        }
        if (update.getCategory() != null) {
            existing.setCategory(update.getCategory());
        }
        return productRepository.save(existing);
    }

    public void deleteProduct(Long id) {
        Product product = getProductById(id);
        productRepository.delete(product);
    }
}