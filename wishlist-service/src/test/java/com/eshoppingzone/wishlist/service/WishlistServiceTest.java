package com.eshoppingzone.wishlist.service;

import com.eshoppingzone.wishlist.dto.WishlistItemResponse;
import com.eshoppingzone.wishlist.entity.WishlistItem;
import com.eshoppingzone.wishlist.exception.InvalidRequestException;
import com.eshoppingzone.wishlist.repository.WishlistItemRepository;
import com.eshoppingzone.wishlist.service.impl.WishlistServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WishlistServiceTest {

    @Mock
    private WishlistItemRepository repository;

    @InjectMocks
    private WishlistServiceImpl service;

    @Test
    void addItemSavesNewProduct() {
        when(repository.findByCustomerIdAndProductId(1L, 10L)).thenReturn(Optional.empty());
        when(repository.save(any(WishlistItem.class))).thenAnswer(inv -> inv.getArgument(0));

        WishlistItemResponse response = service.addItem(1L, 10L);

        assertEquals(10L, response.getProductId());
        verify(repository).save(any(WishlistItem.class));
    }

    @Test
    void addItemIsIdempotentForExistingProduct() {
        WishlistItem existing = WishlistItem.builder().wishlistItemId(5L).customerId(1L).productId(10L).build();
        when(repository.findByCustomerIdAndProductId(1L, 10L)).thenReturn(Optional.of(existing));

        WishlistItemResponse response = service.addItem(1L, 10L);

        assertEquals(5L, response.getWishlistItemId());
        verify(repository, never()).save(any());
    }

    @Test
    void addItemRejectsMissingIds() {
        assertThrows(InvalidRequestException.class, () -> service.addItem(null, 10L));
    }
}
