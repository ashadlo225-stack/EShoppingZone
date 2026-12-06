package com.eshoppingzone.wishlist.service;

import com.eshoppingzone.wishlist.dto.WishlistItemResponse;

import java.util.List;

public interface WishlistService {

    List<WishlistItemResponse> getWishlist(Long customerId);

    WishlistItemResponse addItem(Long customerId, Long productId);

    void removeItem(Long customerId, Long productId);

    void clear(Long customerId);

    boolean contains(Long customerId, Long productId);

    long count(Long customerId);
}
