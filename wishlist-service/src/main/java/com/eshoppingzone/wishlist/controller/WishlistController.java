package com.eshoppingzone.wishlist.controller;

import com.eshoppingzone.wishlist.dto.ApiResponse;
import com.eshoppingzone.wishlist.dto.WishlistItemResponse;
import com.eshoppingzone.wishlist.service.WishlistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wishlists")
@RequiredArgsConstructor
@Tag(name = "Wishlist", description = "Customer wishlist management")
public class WishlistController {

    private final WishlistService wishlistService;

    @GetMapping("/{customerId}")
    @Operation(summary = "List the wishlist of a customer, newest first")
    public ResponseEntity<ApiResponse<List<WishlistItemResponse>>> getWishlist(@PathVariable Long customerId) {
        return ResponseEntity.ok(ApiResponse.ok(wishlistService.getWishlist(customerId)));
    }

    @PostMapping("/{customerId}/items/{productId}")
    @Operation(summary = "Add a product to the wishlist (idempotent)")
    public ResponseEntity<ApiResponse<WishlistItemResponse>> addItem(@PathVariable Long customerId,
                                                                    @PathVariable Long productId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Added to wishlist", wishlistService.addItem(customerId, productId)));
    }

    @DeleteMapping("/{customerId}/items/{productId}")
    @Operation(summary = "Remove a product from the wishlist")
    public ResponseEntity<ApiResponse<Void>> removeItem(@PathVariable Long customerId, @PathVariable Long productId) {
        wishlistService.removeItem(customerId, productId);
        return ResponseEntity.ok(ApiResponse.ok("Removed from wishlist", null));
    }

    @DeleteMapping("/{customerId}")
    @Operation(summary = "Empty the wishlist of a customer")
    public ResponseEntity<ApiResponse<Void>> clear(@PathVariable Long customerId) {
        wishlistService.clear(customerId);
        return ResponseEntity.ok(ApiResponse.ok("Wishlist cleared", null));
    }

    @GetMapping("/{customerId}/items/{productId}/exists")
    @Operation(summary = "Check whether a product is wishlisted")
    public ResponseEntity<ApiResponse<Boolean>> contains(@PathVariable Long customerId, @PathVariable Long productId) {
        return ResponseEntity.ok(ApiResponse.ok(wishlistService.contains(customerId, productId)));
    }

    @GetMapping("/{customerId}/count")
    @Operation(summary = "Number of wishlisted products")
    public ResponseEntity<ApiResponse<Long>> count(@PathVariable Long customerId) {
        return ResponseEntity.ok(ApiResponse.ok(wishlistService.count(customerId)));
    }
}
