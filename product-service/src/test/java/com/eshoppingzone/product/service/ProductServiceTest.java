package com.eshoppingzone.product.service;

import com.eshoppingzone.product.dto.ProductRequest;
import com.eshoppingzone.product.dto.ProductResponse;
import com.eshoppingzone.product.entity.Product;
import com.eshoppingzone.product.exception.ResourceNotFoundException;
import com.eshoppingzone.product.mapper.ProductMapper;
import com.eshoppingzone.product.repository.ProductRepository;
import com.eshoppingzone.product.service.impl.ProductServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Spy
    private ProductMapper productMapper = new ProductMapper();

    private ProductServiceImpl productService;

    @BeforeEach
    void setUp() {
        productService = new ProductServiceImpl(productRepository, productMapper);
    }

    @Test
    @DisplayName("Should add product successfully")
    void shouldAddProduct() {
        ProductRequest request = ProductRequest.builder()
                .productName("Sony WH-1000XM5")
                .productType("Audio")
                .category("Electronics")
                .manufacturer("Sony")
                .rating(4.8)
                .price(new BigDecimal("399.99"))
                .description("Noise cancelling headphones")
                .specification("Bluetooth 5.2")
                .build();

        Product savedProduct = Product.builder()
                .productId(1L)
                .productName("Sony WH-1000XM5")
                .productType("Audio")
                .category("Electronics")
                .manufacturer("Sony")
                .rating(4.8)
                .price(new BigDecimal("399.99"))
                .description("Noise cancelling headphones")
                .specification("Bluetooth 5.2")
                .build();

        when(productRepository.save(any(Product.class))).thenReturn(savedProduct);

        ProductResponse response = productService.addProduct(request);

        assertNotNull(response);
        assertEquals(1L, response.getProductId());
        assertEquals("Sony WH-1000XM5", response.getProductName());
        assertEquals(new BigDecimal("399.99"), response.getPrice());
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    @DisplayName("Should find product by ID")
    void shouldFindProductById() {
        Product product = Product.builder()
                .productId(5L)
                .productName("Clean Architecture")
                .category("Books")
                .price(new BigDecimal("38.50"))
                .build();

        when(productRepository.findById(5L)).thenReturn(Optional.of(product));

        ProductResponse response = productService.getProductById(5L);

        assertNotNull(response);
        assertEquals(5L, response.getProductId());
        assertEquals("Clean Architecture", response.getProductName());
    }

    @Test
    @DisplayName("Should throw ResourceNotFoundException when product does not exist")
    void shouldThrowWhenProductNotFound() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> productService.getProductById(999L));
    }

    @Test
    @DisplayName("Should search products by keyword")
    void shouldSearchProductsByKeyword() {
        Product p1 = Product.builder().productId(1L).productName("Apple iPhone").category("Electronics").price(new BigDecimal("999.00")).build();
        Product p2 = Product.builder().productId(2L).productName("Apple Watch").category("Electronics").price(new BigDecimal("399.00")).build();

        when(productRepository.searchApprovedByKeyword(com.eshoppingzone.product.entity.ProductStatus.APPROVED, "apple"))
                .thenReturn(Arrays.asList(p1, p2));

        List<ProductResponse> responses = productService.searchProducts("apple");

        assertEquals(2, responses.size());
        verify(productRepository, times(1))
                .searchApprovedByKeyword(com.eshoppingzone.product.entity.ProductStatus.APPROVED, "apple");
    }
}
