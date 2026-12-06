package com.eshoppingzone.product.service.impl;

import com.eshoppingzone.product.dto.ProductRequest;
import com.eshoppingzone.product.dto.ProductResponse;
import com.eshoppingzone.product.entity.Product;
import com.eshoppingzone.product.exception.ResourceNotFoundException;
import com.eshoppingzone.product.mapper.ProductMapper;
import com.eshoppingzone.product.repository.ProductRepository;
import com.eshoppingzone.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductServiceImpl.class);

    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    @Override
    @Transactional
    public ProductResponse addProduct(ProductRequest request) {
        log.info("Adding new product: {} under category: {}", request.getProductName(), request.getCategory());
        Product product = productMapper.toEntity(request);
        Product savedProduct = productRepository.save(product);
        log.info("Product added with ID: {}", savedProduct.getProductId());
        return productMapper.toResponse(savedProduct);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        return productRepository.findByStatus(com.eshoppingzone.product.entity.ProductStatus.APPROVED)
                .stream()
                .map(productMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProductsAdmin(String search, String status) {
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
        return products.stream()
                .map(productMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ProductResponse getProductById(Long productId) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));
        return productMapper.toResponse(product);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByName(String name) {
        return productRepository.findByStatusAndProductNameContainingIgnoreCase(com.eshoppingzone.product.entity.ProductStatus.APPROVED, name)
                .stream()
                .map(productMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByCategory(String category) {
        return productRepository.findByStatusAndCategoryIgnoreCase(com.eshoppingzone.product.entity.ProductStatus.APPROVED, category)
                .stream()
                .map(productMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> getProductsByType(String type) {
        return productRepository.findByStatusAndProductTypeIgnoreCase(com.eshoppingzone.product.entity.ProductStatus.APPROVED, type)
                .stream()
                .map(productMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductResponse> searchProducts(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllProducts();
        }
        return productRepository.searchApprovedByKeyword(com.eshoppingzone.product.entity.ProductStatus.APPROVED, keyword.trim())
                .stream()
                .map(productMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getAllCategories() {
        return productRepository.findDistinctCategories();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getAllProductTypes() {
        return productRepository.findDistinctProductTypes();
    }

    @Override
    @Transactional
    public ProductResponse updateProduct(Long productId, ProductRequest request) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));

        product.setProductName(request.getProductName());
        product.setProductType(request.getProductType());
        product.setCategory(request.getCategory());
        if (request.getRating() != null) {
            product.setRating(request.getRating());
        }
        product.setManufacturer(request.getManufacturer());
        product.setImage((request.getImage() != null && !request.getImage().isBlank())
                ? request.getImage()
                : ProductMapper.DEFAULT_PRODUCT_IMAGE);
        product.setPrice(request.getPrice());
        product.setDescription(request.getDescription());
        product.setSpecification(request.getSpecification());
        if (request.getStockQuantity() != null) {
            product.setStockQuantity(request.getStockQuantity());
        }

        Product updatedProduct = productRepository.save(product);
        log.info("Product ID: {} updated successfully", productId);
        return productMapper.toResponse(updatedProduct);
    }

    @Override
    @Transactional
    public void deleteProduct(Long productId) {
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Product not found with ID: " + productId);
        }
        productRepository.deleteById(productId);
        log.info("Product ID: {} deleted successfully", productId);
    }

    @Override
    @Transactional
    public ProductResponse deductStock(Long productId, Integer quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));
        int currentStock = (product.getStockQuantity() != null) ? product.getStockQuantity() : 0;
        int qtyToDeduct = (quantity != null && quantity > 0) ? quantity : 1;
        if (currentStock < qtyToDeduct) {
            throw new com.eshoppingzone.product.exception.InsufficientStockException(
                    "Product '" + product.getProductName() + "' is out of stock or has insufficient quantity! (Available: " + currentStock + ", Requested: " + qtyToDeduct + ")");
        }
        product.setStockQuantity(currentStock - qtyToDeduct);
        Product saved = productRepository.save(product);
        log.info("Deducted {} units from Product ID: {}. Remaining stock: {}", qtyToDeduct, productId, saved.getStockQuantity());
        return productMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public ProductResponse updateRating(Long productId, Double rating) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));
        product.setRating(rating);
        log.info("Updated average rating of Product ID: {} to {}", productId, rating);
        return productMapper.toResponse(productRepository.save(product));
    }

    @Override
    @Transactional
    public ProductResponse addStock(Long productId, Integer quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + productId));
        int currentStock = (product.getStockQuantity() != null) ? product.getStockQuantity() : 0;
        int qtyToAdd = (quantity != null && quantity > 0) ? quantity : 1;
        product.setStockQuantity(currentStock + qtyToAdd);
        Product saved = productRepository.save(product);
        log.info("Restocked {} units to Product ID: {}. New stock: {}", qtyToAdd, productId, saved.getStockQuantity());
        return productMapper.toResponse(saved);
    }
}
