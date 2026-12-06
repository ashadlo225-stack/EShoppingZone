package com.eshoppingzone.website.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WishlistItemDto {
    private Long wishlistItemId;
    private Long customerId;
    private Long productId;
    private String addedAt;
}
