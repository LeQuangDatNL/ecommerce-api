package com.dat.ecommerce.repository;

import com.dat.ecommerce.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {
    List<Product> findByCategoryId(Long categoryId);
    
    // Search by name (LIKE query)
    List<Product> findByNameContainingIgnoreCase(String name);
    
    // Search by category
    List<Product> findByCategory_Id(Long categoryId);
    
    // Search by name AND category
    @Query("SELECT p FROM Product p WHERE " +
           "LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%')) " +
           "AND p.category.id = :categoryId")
    List<Product> searchByNameAndCategory(@Param("name") String name, 
                                          @Param("categoryId") Long categoryId);
    
    // Search by name OR category (nếu chỉ1 trong 2)
    @Query("SELECT p FROM Product p WHERE " +
           "LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%')) " +
           "OR p.category.id = :categoryId")
    List<Product> searchByNameOrCategory(@Param("name") String name, 
                                         @Param("categoryId") Long categoryId);
}