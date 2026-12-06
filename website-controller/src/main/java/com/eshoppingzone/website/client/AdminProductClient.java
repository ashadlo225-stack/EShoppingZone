package com.eshoppingzone.website.client;

import com.eshoppingzone.website.dto.ApiResponse;
import com.eshoppingzone.website.dto.CategoryDto;
import com.eshoppingzone.website.dto.ProductDto;
import com.eshoppingzone.website.dto.ProductRequestDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "admin-product-client", url = "${services.product-service.url:http://localhost:8082}")
public interface AdminProductClient {

    // Products
    @GetMapping("/api/admin/products")
    ApiResponse<List<ProductDto>> getAllProducts(
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "status", required = false) String status);

    @GetMapping("/api/admin/products/{id}")
    ApiResponse<ProductDto> getProductById(@PathVariable("id") Long id);

    @PostMapping("/api/admin/products")
    ApiResponse<ProductDto> addProduct(@RequestBody ProductRequestDto request);

    @PutMapping("/api/admin/products/{id}")
    ApiResponse<ProductDto> updateProduct(@PathVariable("id") Long id, @RequestBody ProductRequestDto request);

    @DeleteMapping("/api/admin/products/{id}")
    ApiResponse<Void> deleteProduct(@PathVariable("id") Long id);

    @PutMapping("/api/admin/products/{id}/approve")
    ApiResponse<ProductDto> approveProduct(@PathVariable("id") Long id);

    @PutMapping("/api/admin/products/{id}/reject")
    ApiResponse<ProductDto> rejectProduct(@PathVariable("id") Long id);

    // Categories
    @GetMapping("/api/admin/categories")
    ApiResponse<List<CategoryDto>> getAllCategories();

    @GetMapping("/api/admin/categories/{id}")
    ApiResponse<CategoryDto> getCategoryById(@PathVariable("id") Long id);

    @PostMapping("/api/admin/categories")
    ApiResponse<CategoryDto> createCategory(@RequestBody CategoryDto request);

    @PutMapping("/api/admin/categories/{id}")
    ApiResponse<CategoryDto> updateCategory(@PathVariable("id") Long id, @RequestBody CategoryDto request);

    @DeleteMapping("/api/admin/categories/{id}")
    ApiResponse<Void> deleteCategory(@PathVariable("id") Long id);

    @PutMapping("/api/admin/categories/{id}/activate")
    ApiResponse<CategoryDto> activateCategory(@PathVariable("id") Long id);

    @PutMapping("/api/admin/categories/{id}/deactivate")
    ApiResponse<CategoryDto> deactivateCategory(@PathVariable("id") Long id);
}
