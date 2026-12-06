package com.eshoppingzone.website.client;

import com.eshoppingzone.website.dto.ApiResponse;
import com.eshoppingzone.website.dto.CartDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@FeignClient(name = "cart-client", url = "${services.cart-service.url:http://localhost:8083}")
public interface CartClient {

    @GetMapping("/api/carts/{customerId}")
    ApiResponse<CartDto> getCart(@PathVariable("customerId") Long customerId);

    @PostMapping("/api/carts/{customerId}/items")
    ApiResponse<CartDto> addItem(
            @PathVariable("customerId") Long customerId,
            @RequestBody Map<String, Object> itemRequest);

    @PutMapping("/api/carts/{customerId}/items/{itemId}")
    ApiResponse<CartDto> updateItemQuantity(
            @PathVariable("customerId") Long customerId,
            @PathVariable("itemId") Long itemId,
            @RequestParam("quantity") Integer quantity);

    @DeleteMapping("/api/carts/{customerId}/items/{itemId}")
    ApiResponse<CartDto> removeItem(
            @PathVariable("customerId") Long customerId,
            @PathVariable("itemId") Long itemId);

    @DeleteMapping("/api/carts/{customerId}/clear")
    ApiResponse<CartDto> clearCart(@PathVariable("customerId") Long customerId);

    @GetMapping("/api/carts/{customerId}/total")
    ApiResponse<BigDecimal> getCartTotal(@PathVariable("customerId") Long customerId);
}
