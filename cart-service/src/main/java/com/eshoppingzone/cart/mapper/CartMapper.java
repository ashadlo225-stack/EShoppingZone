package com.eshoppingzone.cart.mapper;

import com.eshoppingzone.cart.dto.CartItemResponse;
import com.eshoppingzone.cart.dto.CartResponse;
import com.eshoppingzone.cart.entity.Cart;
import com.eshoppingzone.cart.entity.CartItem;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class CartMapper {

    public CartItemResponse toItemResponse(CartItem item) {
        if (item == null) return null;
        return CartItemResponse.builder()
                .cartItemId(item.getCartItemId())
                .productId(item.getProductId())
                .productName(item.getProductName())
                .productImage(item.getProductImage())
                .price(item.getPrice())
                .quantity(item.getQuantity())
                .subtotal(item.getSubtotal())
                .build();
    }

    public CartResponse toCartResponse(Cart cart) {
        if (cart == null) return null;
        return CartResponse.builder()
                .cartId(cart.getCartId())
                .customerId(cart.getCustomerId())
                .totalPrice(cart.getTotalPrice())
                .items(cart.getItems() != null
                        ? cart.getItems().stream().map(this::toItemResponse).collect(Collectors.toList())
                        : null)
                .build();
    }
}
