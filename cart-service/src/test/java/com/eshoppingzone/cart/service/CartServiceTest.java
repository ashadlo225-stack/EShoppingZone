package com.eshoppingzone.cart.service;

import com.eshoppingzone.cart.client.ProductServiceClient;
import com.eshoppingzone.cart.dto.*;
import com.eshoppingzone.cart.entity.Cart;
import com.eshoppingzone.cart.entity.CartItem;
import com.eshoppingzone.cart.mapper.CartMapper;
import com.eshoppingzone.cart.repository.CartItemRepository;
import com.eshoppingzone.cart.repository.CartRepository;
import com.eshoppingzone.cart.service.impl.CartServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private ProductServiceClient productServiceClient;

    @Spy
    private CartMapper cartMapper = new CartMapper();

    private CartServiceImpl cartService;

    @BeforeEach
    void setUp() {
        cartService = new CartServiceImpl(cartRepository, cartItemRepository, productServiceClient, cartMapper);
    }

    @Test
    @DisplayName("Should add item to cart and calculate correct total")
    void shouldAddItemToCart() {
        Long customerId = 1L;
        Long productId = 100L;
        CartItemRequest request = CartItemRequest.builder()
                .productId(productId)
                .quantity(2)
                .build();

        ProductDto productDto = ProductDto.builder()
                .productId(productId)
                .productName("Sample Product")
                .price(new BigDecimal("50.00"))
                .image("sample.jpg")
                .stockQuantity(10)
                .build();

        when(productServiceClient.getProductById(productId))
                .thenReturn(ApiResponse.ok(productDto));

        Cart existingCart = Cart.builder()
                .cartId(1L)
                .customerId(customerId)
                .items(new ArrayList<>())
                .totalPrice(BigDecimal.ZERO)
                .build();

        when(cartRepository.findByCustomerId(customerId)).thenReturn(Optional.of(existingCart));
        when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CartResponse response = cartService.addItemToCart(customerId, request);

        assertNotNull(response);
        assertEquals(1, response.getItems().size());
        assertEquals(new BigDecimal("100.00"), response.getTotalPrice());
        assertEquals(2, response.getItems().get(0).getQuantity());
        assertEquals(new BigDecimal("100.00"), response.getItems().get(0).getSubtotal());
    }

    @Test
    @DisplayName("Should clear customer cart")
    void shouldClearCart() {
        Long customerId = 1L;
        Cart cart = Cart.builder()
                .cartId(1L)
                .customerId(customerId)
                .items(new ArrayList<>())
                .totalPrice(new BigDecimal("150.00"))
                .build();

        CartItem item = CartItem.builder()
                .cartItemId(10L)
                .productId(100L)
                .productName("Item 1")
                .price(new BigDecimal("150.00"))
                .quantity(1)
                .subtotal(new BigDecimal("150.00"))
                .cart(cart)
                .build();
        cart.getItems().add(item);

        when(cartRepository.findByCustomerId(customerId)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(Cart.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CartResponse response = cartService.clearCart(customerId);

        assertNotNull(response);
        assertEquals(0, response.getItems().size());
        assertEquals(BigDecimal.ZERO, response.getTotalPrice());
    }
}
