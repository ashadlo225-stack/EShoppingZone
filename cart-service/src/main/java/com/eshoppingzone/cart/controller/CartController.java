package com.eshoppingzone.cart.controller;

import com.eshoppingzone.cart.dto.ApiResponse;
import com.eshoppingzone.cart.dto.CartItemRequest;
import com.eshoppingzone.cart.dto.CartResponse;
import com.eshoppingzone.cart.service.CartService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping({"/api/carts", "/api/cart"})
@RequiredArgsConstructor
@Tag(name = "Shopping Cart", description = "Endpoints for cart management, adding items, updating quantities, and total calculations")
public class CartController {

    private final CartService cartService;

    @GetMapping("/{customerId}")
    @Operation(summary = "Get customer shopping cart")
    public ResponseEntity<ApiResponse<CartResponse>> getCart(@PathVariable Long customerId) {
        CartResponse response = cartService.getCartByCustomerId(customerId);
        return ResponseEntity.ok(ApiResponse.ok("Cart retrieved", response));
    }

    @PostMapping("/{customerId}/items")
    @Operation(summary = "Add an item to the customer shopping cart")
    public ResponseEntity<ApiResponse<CartResponse>> addItem(
            @PathVariable Long customerId,
            @Valid @RequestBody CartItemRequest request) {
        CartResponse response = cartService.addItemToCart(customerId, request);
        return ResponseEntity.ok(ApiResponse.ok("Item added to cart", response));
    }

    @PutMapping("/{customerId}/items/{itemId}")
    @Operation(summary = "Update quantity of an item in the cart")
    public ResponseEntity<ApiResponse<CartResponse>> updateItemQuantity(
            @PathVariable Long customerId,
            @PathVariable Long itemId,
            @RequestParam Integer quantity) {
        CartResponse response = cartService.updateItemQuantity(customerId, itemId, quantity);
        return ResponseEntity.ok(ApiResponse.ok("Item quantity updated", response));
    }

    @DeleteMapping("/{customerId}/items/{itemId}")
    @Operation(summary = "Remove an item from the cart")
    public ResponseEntity<ApiResponse<CartResponse>> removeItem(
            @PathVariable Long customerId,
            @PathVariable Long itemId) {
        CartResponse response = cartService.removeItemFromCart(customerId, itemId);
        return ResponseEntity.ok(ApiResponse.ok("Item removed from cart", response));
    }

    @DeleteMapping("/{customerId}/clear")
    @Operation(summary = "Clear all items from the cart")
    public ResponseEntity<ApiResponse<CartResponse>> clearCart(@PathVariable Long customerId) {
        CartResponse response = cartService.clearCart(customerId);
        return ResponseEntity.ok(ApiResponse.ok("Cart cleared", response));
    }

    @GetMapping("/{customerId}/total")
    @Operation(summary = "Get authoritative total price for the cart")
    public ResponseEntity<ApiResponse<BigDecimal>> getCartTotal(@PathVariable Long customerId) {
        BigDecimal total = cartService.getCartTotal(customerId);
        return ResponseEntity.ok(ApiResponse.ok("Cart total retrieved", total));
    }
}
