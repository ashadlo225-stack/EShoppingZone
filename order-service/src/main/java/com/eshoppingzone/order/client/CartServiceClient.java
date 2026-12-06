package com.eshoppingzone.order.client;

import com.eshoppingzone.order.dto.ApiResponse;
import com.eshoppingzone.order.dto.client.CartDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "cart-service", url = "${services.cart-service.url:http://localhost:8083}")
public interface CartServiceClient {

    @GetMapping("/api/carts/{customerId}")
    ApiResponse<CartDto> getCartByCustomerId(@PathVariable("customerId") Long customerId);

    @DeleteMapping("/api/carts/{customerId}/items/{itemId}")
    ApiResponse<CartDto> removeItem(@PathVariable("customerId") Long customerId, @PathVariable("itemId") Long itemId);

    @DeleteMapping("/api/carts/{customerId}/clear")
    ApiResponse<CartDto> clearCart(@PathVariable("customerId") Long customerId);
}
