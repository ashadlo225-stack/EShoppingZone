package com.eshoppingzone.product.controller;

import com.eshoppingzone.product.dto.ApiResponse;
import com.eshoppingzone.product.dto.ProductRequest;
import com.eshoppingzone.product.dto.ProductResponse;
import com.eshoppingzone.product.entity.Category;
import com.eshoppingzone.product.entity.Product;
import com.eshoppingzone.product.entity.ProductStatus;
import com.eshoppingzone.product.exception.ResourceNotFoundException;
import com.eshoppingzone.product.mapper.ProductMapper;
import com.eshoppingzone.product.repository.CategoryRepository;
import com.eshoppingzone.product.repository.ProductRepository;
import com.eshoppingzone.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@Tag(name = "Admin Product APIs", description = "Administration of Catalog Products and Categories")
public class AdminProductController {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;
    private final ProductService productService;

    // ================= PRODUCT MANAGEMENT =================

    @GetMapping("/products")
    @Operation(summary = "Get all products including pending/rejected for admin")
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getAllAdminProducts(
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "status", required = false) String status) {
        List<Product> products = productRepository.findAll();
        if (search != null && !search.isBlank()) {
            String q = search.trim().toLowerCase();
            products = products.stream()
                    .filter(p -> (p.getProductName() != null && p.getProductName().toLowerCase().contains(q)) ||
                            (p.getCategory() != null && p.getCategory().toLowerCase().contains(q)) ||
                            (p.getManufacturer() != null && p.getManufacturer().toLowerCase().contains(q)))
                    .collect(Collectors.toList());
        }
        if (status != null && !status.isBlank()) {
            products = products.stream()
                    .filter(p -> p.getStatus() != null && p.getStatus().name().equalsIgnoreCase(status))
                    .collect(Collectors.toList());
        }
        List<ProductResponse> responses = products.stream()
                .map(productMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.ok("Admin products retrieved", responses));
    }

    @GetMapping("/products/{id}")
    @Operation(summary = "Get product details by ID")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductById(@PathVariable Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));
        return ResponseEntity.ok(ApiResponse.ok("Product retrieved", productMapper.toResponse(product)));
    }

    @PostMapping("/products")
    @Operation(summary = "Create a product directly as approved admin product")
    public ResponseEntity<ApiResponse<ProductResponse>> addProduct(@Valid @RequestBody ProductRequest request) {
        ProductResponse response = productService.addProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Product created successfully", response));
    }

    @PutMapping("/products/{id}")
    @Operation(summary = "Update product details")
    public ResponseEntity<ApiResponse<ProductResponse>> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {
        ProductResponse response = productService.updateProduct(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Product updated successfully", response));
    }

    @DeleteMapping("/products/{id}")
    @Operation(summary = "Permanently delete a product")
    public ResponseEntity<ApiResponse<Void>> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok(ApiResponse.ok("Product deleted successfully", null));
    }

    @PutMapping("/products/{id}/approve")
    @Operation(summary = "Approve product listing")
    public ResponseEntity<ApiResponse<ProductResponse>> approveProduct(@PathVariable Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));
        product.setStatus(ProductStatus.APPROVED);
        Product saved = productRepository.save(product);
        return ResponseEntity.ok(ApiResponse.ok("Product approved successfully", productMapper.toResponse(saved)));
    }

    @PutMapping("/products/{id}/reject")
    @Operation(summary = "Reject product listing")
    public ResponseEntity<ApiResponse<ProductResponse>> rejectProduct(@PathVariable Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + id));
        product.setStatus(ProductStatus.REJECTED);
        Product saved = productRepository.save(product);
        return ResponseEntity.ok(ApiResponse.ok("Product rejected", productMapper.toResponse(saved)));
    }

    // ================= CATEGORY MANAGEMENT =================

    @GetMapping("/categories")
    @Operation(summary = "Get all categories")
    public ResponseEntity<ApiResponse<List<Category>>> getAllCategories() {
        List<Category> categories = categoryRepository.findAll();
        return ResponseEntity.ok(ApiResponse.ok("Categories retrieved", categories));
    }

    @GetMapping("/categories/{id}")
    @Operation(summary = "Get category by ID")
    public ResponseEntity<ApiResponse<Category>> getCategoryById(@PathVariable Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));
        return ResponseEntity.ok(ApiResponse.ok("Category retrieved", category));
    }

    @PostMapping("/categories")
    @Operation(summary = "Create a new category")
    public ResponseEntity<ApiResponse<Category>> createCategory(@Valid @RequestBody Category request) {
        if (categoryRepository.existsByCategoryNameIgnoreCase(request.getCategoryName())) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Category name already exists"));
        }
        Category saved = categoryRepository.save(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok("Category created successfully", saved));
    }

    @PutMapping("/categories/{id}")
    @Operation(summary = "Update category details")
    public ResponseEntity<ApiResponse<Category>> updateCategory(@PathVariable Long id, @Valid @RequestBody Category request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));
        category.setCategoryName(request.getCategoryName());
        category.setDescription(request.getDescription());
        if (request.getActive() != null) {
            category.setActive(request.getActive());
        }
        Category saved = categoryRepository.save(category);
        return ResponseEntity.ok(ApiResponse.ok("Category updated successfully", saved));
    }

    @DeleteMapping("/categories/{id}")
    @Operation(summary = "Delete category")
    public ResponseEntity<ApiResponse<Void>> deleteCategory(@PathVariable Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new ResourceNotFoundException("Category not found with ID: " + id);
        }
        categoryRepository.deleteById(id);
        return ResponseEntity.ok(ApiResponse.ok("Category deleted successfully", null));
    }

    @PutMapping("/categories/{id}/activate")
    @Operation(summary = "Activate category")
    public ResponseEntity<ApiResponse<Category>> activateCategory(@PathVariable Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));
        category.setActive(true);
        Category saved = categoryRepository.save(category);
        return ResponseEntity.ok(ApiResponse.ok("Category activated", saved));
    }

    @PutMapping("/categories/{id}/deactivate")
    @Operation(summary = "Deactivate category")
    public ResponseEntity<ApiResponse<Category>> deactivateCategory(@PathVariable Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));
        category.setActive(false);
        Category saved = categoryRepository.save(category);
        return ResponseEntity.ok(ApiResponse.ok("Category deactivated", saved));
    }
}
