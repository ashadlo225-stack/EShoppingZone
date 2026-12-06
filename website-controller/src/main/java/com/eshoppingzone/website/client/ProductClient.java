package com.eshoppingzone.website.client;

import com.eshoppingzone.website.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "product-client", url = "${services.product-service.url:http://localhost:8082}")
public interface ProductClient {

    @GetMapping("/api/products")
    ApiResponse<List<ProductDto>> getAllProducts(@RequestParam(value = "search", required = false) String search);

    @GetMapping("/api/products/all")
    ApiResponse<List<ProductDto>> getAllProductsMerchant(
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "status", required = false) String status);

    @GetMapping("/api/products/{id}")
    ApiResponse<ProductDto> getProductById(@PathVariable("id") Long id);

    @GetMapping("/api/products/category/{category}")
    ApiResponse<List<ProductDto>> getProductsByCategory(@PathVariable("category") String category);

    @GetMapping("/api/products/categories")
    ApiResponse<List<String>> getAllCategories();

    @PostMapping("/api/products")
    ApiResponse<ProductDto> addProduct(@RequestBody ProductRequestDto request);

    @PutMapping("/api/products/{id}")
    ApiResponse<ProductDto> updateProduct(@PathVariable("id") Long id, @RequestBody ProductRequestDto request);

    @DeleteMapping("/api/products/{id}")
    ApiResponse<Void> deleteProduct(@PathVariable("id") Long id);

    @PutMapping("/api/products/{id}/deduct-stock")
    ApiResponse<ProductDto> deductStock(@PathVariable("id") Long id, @RequestParam("quantity") Integer quantity);

    @PutMapping("/api/products/{id}/add-stock")
    ApiResponse<ProductDto> addStock(@PathVariable("id") Long id, @RequestParam("quantity") Integer quantity);
}
