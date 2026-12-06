package com.eshoppingzone.product.service;

import com.eshoppingzone.product.dto.ProductRequest;
import com.eshoppingzone.product.dto.ProductResponse;

import java.util.List;

public interface ProductService {
    ProductResponse addProduct(ProductRequest request);
    List<ProductResponse> getAllProducts();
    List<ProductResponse> getAllProductsAdmin(String search, String status);
    ProductResponse getProductById(Long productId);
    List<ProductResponse> getProductsByName(String name);
    List<ProductResponse> getProductsByCategory(String category);
    List<ProductResponse> getProductsByType(String type);
    List<ProductResponse> searchProducts(String keyword);
    List<String> getAllCategories();
    List<String> getAllProductTypes();
    ProductResponse updateProduct(Long productId, ProductRequest request);
    void deleteProduct(Long productId);
    ProductResponse deductStock(Long productId, Integer quantity);
    ProductResponse updateRating(Long productId, Double rating);
    ProductResponse addStock(Long productId, Integer quantity);
}
