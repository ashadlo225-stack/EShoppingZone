package com.eshoppingzone.wishlist.service.impl;

import com.eshoppingzone.wishlist.dto.WishlistItemResponse;
import com.eshoppingzone.wishlist.entity.WishlistItem;
import com.eshoppingzone.wishlist.exception.InvalidRequestException;
import com.eshoppingzone.wishlist.repository.WishlistItemRepository;
import com.eshoppingzone.wishlist.service.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WishlistServiceImpl implements WishlistService {

    private final WishlistItemRepository repository;

    @Override
    @Transactional(readOnly = true)
    public List<WishlistItemResponse> getWishlist(Long customerId) {
        return repository.findByCustomerIdOrderByAddedAtDesc(customerId).stream().map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public WishlistItemResponse addItem(Long customerId, Long productId) {
        if (customerId == null || productId == null) {
            throw new InvalidRequestException("customerId and productId are required");
        }
        // Adding the same product twice is a no-op so the call stays idempotent.
        WishlistItem item = repository.findByCustomerIdAndProductId(customerId, productId)
                .orElseGet(() -> repository.save(WishlistItem.builder()
                        .customerId(customerId)
                        .productId(productId)
                        .build()));
        return toResponse(item);
    }

    @Override
    @Transactional
    public void removeItem(Long customerId, Long productId) {
        repository.deleteByCustomerIdAndProductId(customerId, productId);
    }

    @Override
    @Transactional
    public void clear(Long customerId) {
        repository.deleteByCustomerId(customerId);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean contains(Long customerId, Long productId) {
        return repository.existsByCustomerIdAndProductId(customerId, productId);
    }

    @Override
    @Transactional(readOnly = true)
    public long count(Long customerId) {
        return repository.countByCustomerId(customerId);
    }

    private WishlistItemResponse toResponse(WishlistItem item) {
        return WishlistItemResponse.builder()
                .wishlistItemId(item.getWishlistItemId())
                .customerId(item.getCustomerId())
                .productId(item.getProductId())
                .addedAt(item.getAddedAt())
                .build();
    }
}
