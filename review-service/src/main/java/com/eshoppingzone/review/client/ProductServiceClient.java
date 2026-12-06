package com.eshoppingzone.review.client;

import com.eshoppingzone.review.dto.ApiResponse;
import com.eshoppingzone.review.dto.ProductRatingDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "product-service", url = "${services.product-service.url:http://localhost:8082}")
public interface ProductServiceClient {

    @GetMapping("/api/products/{id}")
    ApiResponse<ProductRatingDto> getProduct(@PathVariable("id") Long id);

    @PutMapping("/api/products/{id}/rating")
    ApiResponse<ProductRatingDto> updateRating(@PathVariable("id") Long id, @RequestParam("rating") Double rating);
}
