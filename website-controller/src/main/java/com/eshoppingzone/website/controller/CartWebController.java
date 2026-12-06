package com.eshoppingzone.website.controller;

import com.eshoppingzone.website.client.CartClient;
import com.eshoppingzone.website.dto.ApiResponse;
import com.eshoppingzone.website.dto.CartDto;
import com.eshoppingzone.website.service.WebSessionService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartWebController {

    private static final Logger log = LoggerFactory.getLogger(CartWebController.class);

    private final CartClient cartClient;
    private final WebSessionService sessionService;

    private Long resolveCustomerId() {
        if (sessionService.isLoggedIn()) {
            return sessionService.getCurrentProfileId();
        }
        // Guest user session cart fallback ID
        return 999999L;
    }

    @GetMapping
    public String viewCart(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "5") int size,
            Model model) {
        model.addAttribute("currentUser", sessionService.getCurrentUser());
        model.addAttribute("isLoggedIn", sessionService.isLoggedIn());

        Long customerId = resolveCustomerId();
        try {
            ApiResponse<CartDto> response = cartClient.getCart(customerId);
            if (response != null && response.isSuccess() && response.getData() != null) {
                CartDto cart = response.getData();
                model.addAttribute("cart", cart);
                java.util.List<com.eshoppingzone.website.dto.CartItemDto> items = cart.getItems() != null ? cart.getItems() : java.util.Collections.emptyList();
                com.eshoppingzone.website.dto.PagedResponse<com.eshoppingzone.website.dto.CartItemDto> pagedItems = 
                        com.eshoppingzone.website.dto.PagedResponse.of(items, page, size);
                model.addAttribute("pagedItems", pagedItems);
            } else {
                model.addAttribute("cart", CartDto.builder().build());
                model.addAttribute("pagedItems", com.eshoppingzone.website.dto.PagedResponse.of(java.util.Collections.emptyList(), page, size));
            }
        } catch (Exception e) {
            log.error("Failed to load cart for customer {}: {}", customerId, e.getMessage());
            model.addAttribute("cart", CartDto.builder().build());
            model.addAttribute("pagedItems", com.eshoppingzone.website.dto.PagedResponse.of(java.util.Collections.emptyList(), page, size));
            model.addAttribute("errorMsg", "Cart service is temporarily unavailable.");
        }
        return "cart";
    }

    @PostMapping("/add")
    public String addToCart(
            @RequestParam Long productId,
            @RequestParam(defaultValue = "1") Integer quantity,
            @RequestParam(required = false) String returnUrl,
            RedirectAttributes redirectAttributes) {

        Long customerId = resolveCustomerId();
        try {
            Map<String, Object> req = new HashMap<>();
            req.put("productId", productId);
            req.put("quantity", quantity);

            ApiResponse<CartDto> response = cartClient.addItem(customerId, req);
            if (response != null && response.isSuccess()) {
                redirectAttributes.addFlashAttribute("successMsg", "Item added to cart successfully!");
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", "Failed to add item: " + (response != null ? response.getMessage() : ""));
            }
        } catch (Exception e) {
            log.error("Add to cart error: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Unable to add product to cart: " + e.getMessage());
        }

        if (returnUrl != null && !returnUrl.isBlank()) {
            return "redirect:" + returnUrl;
        }
        return "redirect:/cart";
    }

    @PostMapping("/buy-now")
    public String buyNow(
            @RequestParam Long productId,
            @RequestParam(defaultValue = "1") Integer quantity,
            @RequestParam(required = false) String variant,
            @RequestParam(required = false) BigDecimal priceDelta,
            RedirectAttributes redirectAttributes) {

        StringBuilder redirectUrl = new StringBuilder("/checkout?productId=").append(productId)
                .append("&quantity=").append(quantity);
        if (variant != null && !variant.isBlank()) {
            redirectUrl.append("&variant=").append(java.net.URLEncoder.encode(variant, java.nio.charset.StandardCharsets.UTF_8));
        }
        if (priceDelta != null) {
            redirectUrl.append("&priceDelta=").append(priceDelta);
        }

        if (!sessionService.isLoggedIn()) {
            redirectAttributes.addFlashAttribute("errorMsg", "Please sign in or register to complete instant checkout.");
            return "redirect:/login?redirect=" + java.net.URLEncoder.encode(redirectUrl.toString(), java.nio.charset.StandardCharsets.UTF_8);
        }

        return "redirect:" + redirectUrl.toString();
    }

    @PostMapping("/update")
    public String updateQuantity(
            @RequestParam Long itemId,
            @RequestParam Integer quantity,
            RedirectAttributes redirectAttributes) {

        Long customerId = resolveCustomerId();
        try {
            ApiResponse<CartDto> response = cartClient.updateItemQuantity(customerId, itemId, quantity);
            if (response != null && response.isSuccess()) {
                redirectAttributes.addFlashAttribute("successMsg", "Cart updated.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to update quantity: " + e.getMessage());
        }
        return "redirect:/cart";
    }

    @PostMapping("/api/update")
    @ResponseBody
    public org.springframework.http.ResponseEntity<ApiResponse<CartDto>> updateQuantityAjax(
            @RequestParam Long itemId,
            @RequestParam Integer quantity) {
        Long customerId = resolveCustomerId();
        try {
            ApiResponse<CartDto> response = cartClient.updateItemQuantity(customerId, itemId, quantity);
            return org.springframework.http.ResponseEntity.ok(response);
        } catch (Exception e) {
            return org.springframework.http.ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PostMapping("/remove")
    public String removeItem(@RequestParam Long itemId, RedirectAttributes redirectAttributes) {
        Long customerId = resolveCustomerId();
        try {
            cartClient.removeItem(customerId, itemId);
            redirectAttributes.addFlashAttribute("successMsg", "Item removed from cart.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to remove item.");
        }
        return "redirect:/cart";
    }

    @PostMapping("/clear")
    public String clearCart(RedirectAttributes redirectAttributes) {
        Long customerId = resolveCustomerId();
        try {
            cartClient.clearCart(customerId);
            redirectAttributes.addFlashAttribute("successMsg", "Cart cleared.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to clear cart.");
        }
        return "redirect:/cart";
    }
}
