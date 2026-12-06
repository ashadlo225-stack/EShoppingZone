package com.eshoppingzone.cart.service;

import com.eshoppingzone.cart.dto.CartItemRequest;
import com.eshoppingzone.cart.dto.CartResponse;

import java.math.BigDecimal;

public interface CartService {
    CartResponse getCartByCustomerId(Long customerId);
    CartResponse addItemToCart(Long customerId, CartItemRequest request);
    CartResponse updateItemQuantity(Long customerId, Long itemId, Integer quantity);
    CartResponse removeItemFromCart(Long customerId, Long itemId);
    CartResponse clearCart(Long customerId);
    BigDecimal getCartTotal(Long customerId);
}
