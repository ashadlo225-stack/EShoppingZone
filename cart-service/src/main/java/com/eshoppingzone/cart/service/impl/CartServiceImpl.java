package com.eshoppingzone.cart.service.impl;

import com.eshoppingzone.cart.client.ProductServiceClient;
import com.eshoppingzone.cart.dto.ApiResponse;
import com.eshoppingzone.cart.dto.CartItemRequest;
import com.eshoppingzone.cart.dto.CartResponse;
import com.eshoppingzone.cart.dto.ProductDto;
import com.eshoppingzone.cart.entity.Cart;
import com.eshoppingzone.cart.entity.CartItem;
import com.eshoppingzone.cart.exception.InsufficientStockException;
import com.eshoppingzone.cart.exception.ResourceNotFoundException;
import com.eshoppingzone.cart.exception.ServiceUnavailableException;
import com.eshoppingzone.cart.mapper.CartMapper;
import com.eshoppingzone.cart.repository.CartItemRepository;
import com.eshoppingzone.cart.repository.CartRepository;
import com.eshoppingzone.cart.service.CartService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private static final Logger log = LoggerFactory.getLogger(CartServiceImpl.class);

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductServiceClient productServiceClient;
    private final CartMapper cartMapper;

    private Cart getOrCreateCart(Long customerId) {
        return cartRepository.findByCustomerId(customerId)
                .orElseGet(() -> {
                    log.info("Creating new cart for customer ID: {}", customerId);
                    Cart newCart = Cart.builder()
                            .customerId(customerId)
                            .totalPrice(BigDecimal.ZERO)
                            .build();
                    return cartRepository.save(newCart);
                });
    }

    @Override
    @Transactional
    public CartResponse getCartByCustomerId(Long customerId) {
        Cart cart = getOrCreateCart(customerId);
        return cartMapper.toCartResponse(cart);
    }

    @Override
    @Transactional
    public CartResponse addItemToCart(Long customerId, CartItemRequest request) {
        log.info("Adding product ID: {} (qty: {}) to cart for customer ID: {}",
                request.getProductId(), request.getQuantity(), customerId);

        // Fetch authoritative product details from Product Service
        ProductDto product;
        try {
            ApiResponse<ProductDto> productApiResponse = productServiceClient.getProductById(request.getProductId());
            if (productApiResponse == null || !productApiResponse.isSuccess() || productApiResponse.getData() == null) {
                throw new ResourceNotFoundException("Product not found with ID: " + request.getProductId());
            }
            product = productApiResponse.getData();
        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to communicate with Product Service: {}", e.getMessage());
            throw new ServiceUnavailableException("Product Service is currently unavailable. Please try again later.");
        }

        Cart cart = getOrCreateCart(customerId);

        // Validate stock availability
        int availableStock = product.getStockQuantity() != null ? product.getStockQuantity() : 0;
        if (availableStock <= 0) {
            throw new InsufficientStockException("'" + product.getProductName() + "' is currently out of stock!");
        }

        // Check if item is already in cart
        Optional<CartItem> existingItemOpt = cart.getItems().stream()
                .filter(item -> item.getProductId().equals(request.getProductId()))
                .findFirst();

        if (existingItemOpt.isPresent()) {
            CartItem existingItem = existingItemOpt.get();
            int newTotalQty = existingItem.getQuantity() + request.getQuantity();
            if (newTotalQty > availableStock) {
                throw new InsufficientStockException("Only " + availableStock + " unit(s) available in stock for '" + product.getProductName() + "'. You already have " + existingItem.getQuantity() + " in your cart.");
            }
            existingItem.setQuantity(newTotalQty);
            existingItem.setPrice(product.getPrice()); // Update with latest authoritative price
            existingItem.calculateSubtotal();
        } else {
            if (request.getQuantity() > availableStock) {
                throw new InsufficientStockException("Only " + availableStock + " unit(s) available in stock for '" + product.getProductName() + "'.");
            }
            CartItem newItem = CartItem.builder()
                    .productId(product.getProductId())
                    .productName(product.getProductName())
                    .productImage(product.getImage())
                    .price(product.getPrice())
                    .quantity(request.getQuantity())
                    .build();
            newItem.calculateSubtotal();
            cart.addItem(newItem);
        }

        cart.recalculateTotal();
        Cart savedCart = cartRepository.save(cart);
        log.info("Cart updated successfully for customer ID: {}. Total items: {}, Total Price: {}",
                customerId, savedCart.getItems().size(), savedCart.getTotalPrice());

        return cartMapper.toCartResponse(savedCart);
    }

    @Override
    @Transactional
    public CartResponse updateItemQuantity(Long customerId, Long itemId, Integer quantity) {
        log.info("Updating quantity of item ID: {} to {} for customer ID: {}", itemId, quantity, customerId);

        Cart cart = getOrCreateCart(customerId);
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getCartItemId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found with ID: " + itemId));

        if (quantity <= 0) {
            cart.removeItem(item);
        } else {
            // Verify stock limit
            try {
                ApiResponse<ProductDto> prodResp = productServiceClient.getProductById(item.getProductId());
                if (prodResp != null && prodResp.isSuccess() && prodResp.getData() != null) {
                    ProductDto prod = prodResp.getData();
                    int availableStock = prod.getStockQuantity() != null ? prod.getStockQuantity() : 0;
                    if (availableStock <= 0) {
                        throw new InsufficientStockException("'" + prod.getProductName() + "' is currently out of stock!");
                    }
                    if (quantity > availableStock) {
                        throw new InsufficientStockException("Only " + availableStock + " unit(s) available in stock for '" + prod.getProductName() + "'.");
                    }
                }
            } catch (InsufficientStockException e) {
                throw e;
            } catch (Exception e) {
                log.warn("Could not check stock on quantity update for product ID {}: {}", item.getProductId(), e.getMessage());
            }

            item.setQuantity(quantity);
            item.calculateSubtotal();
            cart.recalculateTotal();
        }

        Cart savedCart = cartRepository.save(cart);
        return cartMapper.toCartResponse(savedCart);
    }

    @Override
    @Transactional
    public CartResponse removeItemFromCart(Long customerId, Long itemId) {
        log.info("Removing item ID: {} from cart for customer ID: {}", itemId, customerId);

        Cart cart = getOrCreateCart(customerId);
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getCartItemId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Cart item not found with ID: " + itemId));

        cart.removeItem(item);
        Cart savedCart = cartRepository.save(cart);
        return cartMapper.toCartResponse(savedCart);
    }

    @Override
    @Transactional
    public CartResponse clearCart(Long customerId) {
        log.info("Clearing all cart items for customer ID: {}", customerId);

        Cart cart = getOrCreateCart(customerId);
        cart.clearItems();
        Cart savedCart = cartRepository.save(cart);
        return cartMapper.toCartResponse(savedCart);
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getCartTotal(Long customerId) {
        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found for customer ID: " + customerId));
        return cart.getTotalPrice();
    }
}
