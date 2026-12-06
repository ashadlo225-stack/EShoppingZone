package com.eshoppingzone.website.client;

import com.eshoppingzone.website.dto.ApiResponse;
import com.eshoppingzone.website.dto.WishlistItemDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "wishlist-client", url = "${services.wishlist-service.url:http://localhost:8091}")
public interface WishlistClient {

    @GetMapping("/api/wishlists/{customerId}")
    ApiResponse<List<WishlistItemDto>> getWishlist(@PathVariable("customerId") Long customerId);

    @PostMapping("/api/wishlists/{customerId}/items/{productId}")
    ApiResponse<WishlistItemDto> addItem(@PathVariable("customerId") Long customerId,
                                         @PathVariable("productId") Long productId);

    @DeleteMapping("/api/wishlists/{customerId}/items/{productId}")
    ApiResponse<Void> removeItem(@PathVariable("customerId") Long customerId,
                                 @PathVariable("productId") Long productId);

    @GetMapping("/api/wishlists/{customerId}/count")
    ApiResponse<Long> count(@PathVariable("customerId") Long customerId);
}
