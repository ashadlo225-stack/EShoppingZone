package com.eshoppingzone.order.client;

import com.eshoppingzone.order.dto.ApiResponse;
import com.eshoppingzone.order.dto.client.ProductDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "product-service", url = "${services.product-service.url:http://localhost:8082}")
public interface ProductServiceClient {

    @GetMapping("/api/products/{id}")
    ApiResponse<ProductDto> getProductById(@PathVariable("id") Long id);

    @org.springframework.web.bind.annotation.PutMapping("/api/products/{id}/deduct-stock")
    ApiResponse<ProductDto> deductStock(
            @PathVariable("id") Long id,
            @org.springframework.web.bind.annotation.RequestParam("quantity") Integer quantity);

    @org.springframework.web.bind.annotation.PutMapping("/api/products/{id}/add-stock")
    ApiResponse<ProductDto> addStock(
            @PathVariable("id") Long id,
            @org.springframework.web.bind.annotation.RequestParam("quantity") Integer quantity);
}
