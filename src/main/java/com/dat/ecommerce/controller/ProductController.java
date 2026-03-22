package com.dat.ecommerce.controller;

import com.dat.ecommerce.entity.Product;
import com.dat.ecommerce.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    @GetMapping("/{id}")
    public Product getProductById(@PathVariable Long id) {
        return productService.getProductById(id);
    }

    @GetMapping("/category/{categoryId}")
    public List<Product> getProductsByCategory(@PathVariable Long categoryId) {
        return productService.getProductsByCategory(categoryId);
    }

    /**
     * SEARCH BY NAME ONLY
     * GET /api/products/search/name?q=iphone
     * Example: http://localhost:8080/api/products/search/name?q=iphone
     */
    @GetMapping("/search/name")
    public List<Product> searchByName(@RequestParam("q") String name) {
        return productService.searchByName(name);
    }

    /**
     * SEARCH BY NAME AND CATEGORY (BOTH required)
     * GET /api/products/search/advanced?name=iphone&categoryId=1
     * Example: http://localhost:8080/api/products/search/advanced?name=iphone&categoryId=1
     */
    @GetMapping("/search/advanced")
    public List<Product> searchByNameAndCategory(
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "categoryId", required = false) Long categoryId) {
        
        if (categoryId == null) {
            return searchByName(name);
        }
        return productService.searchByNameAndCategory(name, categoryId);
    }

    /**
     * FLEXIBLE SEARCH (OR query)
     * GET /api/products/search/flexible?name=iphone&categoryId=1
     * Returns: All iPhones + All products in category 1
     */
    @GetMapping("/search/flexible")
    public List<Product> searchFlexible(
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "categoryId", required = false) Long categoryId) {
        
        if (categoryId == null) {
            return searchByName(name);
        }
        return productService.searchByNameOrCategory(name, categoryId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product createProduct(@RequestBody Product product) {
        return productService.createProduct(product);
    }

    @PutMapping("/{id}")
    public Product updateProduct(@PathVariable Long id, @RequestBody Product product) {
        return productService.updateProduct(id, product);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}