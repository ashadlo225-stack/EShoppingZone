package com.eshoppingzone.website.controller;

import com.eshoppingzone.website.client.CartClient;
import com.eshoppingzone.website.client.ProductClient;
import com.eshoppingzone.website.client.WishlistClient;
import com.eshoppingzone.website.dto.ApiResponse;
import com.eshoppingzone.website.dto.ProductDto;
import com.eshoppingzone.website.dto.WishlistItemDto;
import com.eshoppingzone.website.service.WebSessionService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.*;

@Controller
@RequestMapping("/wishlist")
@RequiredArgsConstructor
public class WishlistWebController {

    private static final Logger log = LoggerFactory.getLogger(WishlistWebController.class);

    private final ProductClient productClient;
    private final CartClient cartClient;
    private final WishlistClient wishlistClient;
    private final WebSessionService sessionService;

    private Long resolveCustomerId() {
        if (sessionService.isLoggedIn()) {
            return sessionService.getCurrentProfileId();
        }
        return 999999L;
    }

    private List<Long> fetchWishlistProductIds(Long customerId) {
        try {
            ApiResponse<List<WishlistItemDto>> resp = wishlistClient.getWishlist(customerId);
            if (resp != null && resp.isSuccess() && resp.getData() != null) {
                return resp.getData().stream().map(WishlistItemDto::getProductId).toList();
            }
        } catch (Exception e) {
            log.warn("Could not load wishlist for customer {}: {}", customerId, e.getMessage());
        }
        return Collections.emptyList();
    }

    @GetMapping
    public String viewWishlist(Model model) {
        model.addAttribute("currentUser", sessionService.getCurrentUser());
        model.addAttribute("isLoggedIn", sessionService.isLoggedIn());

        Long customerId = resolveCustomerId();
        List<Long> productIds = fetchWishlistProductIds(customerId);
        List<ProductDto> wishlistProducts = new ArrayList<>();

        for (Long pid : productIds) {
            try {
                ApiResponse<ProductDto> resp = productClient.getProductById(pid);
                if (resp != null && resp.isSuccess() && resp.getData() != null) {
                    wishlistProducts.add(resp.getData());
                }
            } catch (Exception e) {
                log.warn("Could not fetch wishlist product ID {}: {}", pid, e.getMessage());
            }
        }

        model.addAttribute("wishlistProducts", wishlistProducts);
        model.addAttribute("wishlistCount", wishlistProducts.size());
        return "wishlist";
    }

    @PostMapping("/add/{productId}")
    public String addToWishlist(
            @PathVariable Long productId,
            @RequestParam(required = false) String returnUrl,
            RedirectAttributes redirectAttributes) {

        Long customerId = resolveCustomerId();
        try {
            wishlistClient.addItem(customerId, productId);
            redirectAttributes.addFlashAttribute("successMsg", "❤️ Product added to your Wishlist!");
        } catch (Exception e) {
            log.error("Failed to add product {} to wishlist: {}", productId, e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Unable to update your Wishlist right now.");
        }
        return "redirect:" + (returnUrl != null && !returnUrl.isBlank() ? returnUrl : "/products/" + productId);
    }

    @PostMapping("/remove/{productId}")
    public String removeFromWishlist(
            @PathVariable Long productId,
            @RequestParam(required = false) String returnUrl,
            RedirectAttributes redirectAttributes) {

        Long customerId = resolveCustomerId();
        try {
            wishlistClient.removeItem(customerId, productId);
            redirectAttributes.addFlashAttribute("successMsg", "Product removed from your Wishlist.");
        } catch (Exception e) {
            log.error("Failed to remove product {} from wishlist: {}", productId, e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Unable to update your Wishlist right now.");
        }
        return "redirect:" + (returnUrl != null && !returnUrl.isBlank() ? returnUrl : "/wishlist");
    }

    @PostMapping("/move-to-cart/{productId}")
    public String moveToCart(
            @PathVariable Long productId,
            RedirectAttributes redirectAttributes) {

        Long customerId = resolveCustomerId();
        try {
            Map<String, Object> req = new HashMap<>();
            req.put("productId", productId);
            req.put("quantity", 1);
            cartClient.addItem(customerId, req);

            wishlistClient.removeItem(customerId, productId);

            redirectAttributes.addFlashAttribute("successMsg", "🛍️ Product moved to your Shopping Cart!");
        } catch (Exception e) {
            log.error("Failed to move wishlist item {} to cart: {}", productId, e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Unable to move product to cart: " + e.getMessage());
        }

        return "redirect:/cart";
    }
}
