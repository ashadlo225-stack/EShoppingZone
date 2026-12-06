package com.eshoppingzone.product.repository;

import com.eshoppingzone.product.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByStatus(com.eshoppingzone.product.entity.ProductStatus status);

    List<Product> findByStatusAndProductNameContainingIgnoreCase(com.eshoppingzone.product.entity.ProductStatus status, String productName);

    List<Product> findByStatusAndCategoryIgnoreCase(com.eshoppingzone.product.entity.ProductStatus status, String category);

    List<Product> findByStatusAndProductTypeIgnoreCase(com.eshoppingzone.product.entity.ProductStatus status, String productType);

    List<Product> findByProductNameContainingIgnoreCase(String productName);

    List<Product> findByCategoryIgnoreCase(String category);

    List<Product> findByProductTypeIgnoreCase(String productType);

    @Query("SELECT p FROM Product p WHERE p.status = :status AND (" +
           "LOWER(p.productName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.category) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.manufacturer) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.productType) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Product> searchApprovedByKeyword(@Param("status") com.eshoppingzone.product.entity.ProductStatus status, @Param("keyword") String keyword);

    @Query("SELECT p FROM Product p WHERE " +
           "LOWER(p.productName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.category) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.manufacturer) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.productType) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Product> searchByKeyword(@Param("keyword") String keyword);

    @Query("SELECT DISTINCT p.category FROM Product p WHERE p.status = 'APPROVED'")
    List<String> findDistinctCategories();

    @Query("SELECT DISTINCT p.productType FROM Product p WHERE p.status = 'APPROVED'")
    List<String> findDistinctProductTypes();
}
