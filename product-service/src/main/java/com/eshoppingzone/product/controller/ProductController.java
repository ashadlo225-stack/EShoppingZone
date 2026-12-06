package com.eshoppingzone.product.controller;

import com.eshoppingzone.product.dto.ApiResponse;
import com.eshoppingzone.product.dto.ProductRequest;
import com.eshoppingzone.product.dto.ProductResponse;
import com.eshoppingzone.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Tag(name = "Products", description = "Endpoints for public product catalog search and merchant product management")
public class ProductController {

    private final ProductService productService;

    @PostMapping
    @Operation(summary = "Create a new product (Merchant)")
    public ResponseEntity<ApiResponse<ProductResponse>> addProduct(@Valid @RequestBody ProductRequest request) {
        ProductResponse response = productService.addProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Product created successfully", response));
    }

    @GetMapping
    @Operation(summary = "Get all approved public products or search by keyword")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getAllProducts(
            @RequestParam(required = false) String search) {
        List<ProductResponse> products = (search != null && !search.trim().isEmpty())
                ? productService.searchProducts(search)
                : productService.getAllProducts();
        return ResponseEntity.ok(ApiResponse.ok("Products retrieved", products));
    }

    @GetMapping("/all")
    @Operation(summary = "Get all products including pending/rejected for merchant and internal services")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getAllProductsMerchant(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status) {
        List<ProductResponse> products = productService.getAllProductsAdmin(search, status);
        return ResponseEntity.ok(ApiResponse.ok("All products retrieved", products));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductById(@PathVariable Long id) {
        ProductResponse response = productService.getProductById(id);
        return ResponseEntity.ok(ApiResponse.ok("Product retrieved", response));
    }

    @GetMapping("/name/{name}")
    @Operation(summary = "Get products by name")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getProductsByName(@PathVariable String name) {
        List<ProductResponse> products = productService.getProductsByName(name);
        return ResponseEntity.ok(ApiResponse.ok("Products retrieved", products));
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "Get products by category")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getProductsByCategory(@PathVariable String category) {
        List<ProductResponse> products = productService.getProductsByCategory(category);
        return ResponseEntity.ok(ApiResponse.ok("Products retrieved", products));
    }

    @GetMapping("/type/{type}")
    @Operation(summary = "Get products by product type")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getProductsByType(@PathVariable String type) {
        List<ProductResponse> products = productService.getProductsByType(type);
        return ResponseEntity.ok(ApiResponse.ok("Products retrieved", products));
    }

    @GetMapping("/categories")
    @Operation(summary = "Get all distinct product categories")
    public ResponseEntity<ApiResponse<List<String>>> getAllCategories() {
        List<String> categories = productService.getAllCategories();
        return ResponseEntity.ok(ApiResponse.ok("Categories retrieved", categories));
    }

    @GetMapping("/types")
    @Operation(summary = "Get all distinct product types")
    public ResponseEntity<ApiResponse<List<String>>> getAllProductTypes() {
        List<String> types = productService.getAllProductTypes();
        return ResponseEntity.ok(ApiResponse.ok("Product types retrieved", types));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an existing product (Merchant)")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {
        ProductResponse response = productService.updateProduct(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Product updated successfully", response));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a product (Merchant)")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok(ApiResponse.ok("Product deleted successfully", null));
    }

    @PutMapping("/{id}/rating")
    @Operation(summary = "Set the average rating of a product (called by review-service)")
    public ResponseEntity<ApiResponse<ProductResponse>> updateRating(
            @PathVariable Long id,
            @RequestParam Double rating) {
        return ResponseEntity.ok(ApiResponse.ok("Rating updated successfully", productService.updateRating(id, rating)));
    }

    @PutMapping("/{id}/deduct-stock")
    @Operation(summary = "Deduct product inventory on order placement")
    public ResponseEntity<ApiResponse<ProductResponse>> deductStock(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") Integer quantity) {
        ProductResponse response = productService.deductStock(id, quantity);
        return ResponseEntity.ok(ApiResponse.ok("Stock deducted successfully", response));
    }

    @PutMapping("/{id}/add-stock")
    @Operation(summary = "Restock product inventory on order cancellation or restock")
    public ResponseEntity<ApiResponse<ProductResponse>> addStock(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") Integer quantity) {
        ProductResponse response = productService.addStock(id, quantity);
        return ResponseEntity.ok(ApiResponse.ok("Stock restocked successfully", response));
    }
}
