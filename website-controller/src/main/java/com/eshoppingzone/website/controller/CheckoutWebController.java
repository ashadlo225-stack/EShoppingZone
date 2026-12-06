package com.eshoppingzone.website.controller;

import com.eshoppingzone.website.client.*;
import com.eshoppingzone.website.dto.*;
import com.eshoppingzone.website.service.CouponService;
import com.eshoppingzone.website.service.WebSessionService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/checkout")
@RequiredArgsConstructor
public class CheckoutWebController {

    private static final Logger log = LoggerFactory.getLogger(CheckoutWebController.class);

    private final CartClient cartClient;
    private final ProductClient productClient;
    private final ProfileClient profileClient;
    private final WalletClient walletClient;
    private final OrderClient orderClient;
    private final CouponService couponService;
    private final WebSessionService sessionService;

    private boolean checkAuthentication(Model model, RedirectAttributes redirectAttributes) {
        if (!sessionService.isLoggedIn()) {
            redirectAttributes.addFlashAttribute("errorMsg", "Please sign in or create an account to proceed with checkout.");
            return false;
        }
        if (sessionService.getCurrentUser().isAdmin()) {
            redirectAttributes.addFlashAttribute("infoMsg", "Administrators manage orders and customer fulfillment via the Admin Portal.");
            return false;
        }
        return true;
    }

    @GetMapping
    public String checkout(
            @RequestParam(required = false) Long productId,
            @RequestParam(defaultValue = "1") Integer quantity,
            @RequestParam(required = false) String variant,
            @RequestParam(required = false) BigDecimal priceDelta,
            @RequestParam(required = false) List<Long> selectedProductIds,
            @RequestParam(required = false) String applyCoupon,
            Model model, 
            RedirectAttributes redirectAttributes) {

        if (!checkAuthentication(model, redirectAttributes)) {
            StringBuilder redirectUrl = new StringBuilder("/checkout");
            if (productId != null) {
                redirectUrl.append("?productId=").append(productId).append("&quantity=").append(quantity);
                if (variant != null && !variant.isBlank()) {
                    redirectUrl.append("&variant=").append(java.net.URLEncoder.encode(variant, java.nio.charset.StandardCharsets.UTF_8));
                }
                if (priceDelta != null) {
                    redirectUrl.append("&priceDelta=").append(priceDelta);
                }
                if (applyCoupon != null && !applyCoupon.isBlank()) {
                    redirectUrl.append("&applyCoupon=").append(java.net.URLEncoder.encode(applyCoupon, java.nio.charset.StandardCharsets.UTF_8));
                }
            } else if (selectedProductIds != null && !selectedProductIds.isEmpty()) {
                redirectUrl.append("?selectedProductIds=").append(String.join(",", selectedProductIds.stream().map(String::valueOf).toList()));
                if (applyCoupon != null && !applyCoupon.isBlank()) {
                    redirectUrl.append("&applyCoupon=").append(java.net.URLEncoder.encode(applyCoupon, java.nio.charset.StandardCharsets.UTF_8));
                }
            } else if (applyCoupon != null && !applyCoupon.isBlank()) {
                redirectUrl.append("?applyCoupon=").append(java.net.URLEncoder.encode(applyCoupon, java.nio.charset.StandardCharsets.UTF_8));
            }
            return "redirect:/login?redirect=" + redirectUrl;
        }

        Long customerId = sessionService.getCurrentProfileId();
        model.addAttribute("currentUser", sessionService.getCurrentUser());
        model.addAttribute("isLoggedIn", true);
        model.addAttribute("preappliedCoupon", applyCoupon != null ? applyCoupon.trim().toUpperCase() : "");

        if (productId != null) {
            // Direct Instant Single-Product Buy (Buy Now)
            try {
                ApiResponse<ProductDto> prodResp = productClient.getProductById(productId);
                if (prodResp == null || !prodResp.isSuccess() || prodResp.getData() == null) {
                    redirectAttributes.addFlashAttribute("errorMsg", "Product not found.");
                    return "redirect:/products";
                }
                ProductDto prod = prodResp.getData();
                int availableStock = prod.getStockQuantity() != null ? prod.getStockQuantity() : 0;
                if (availableStock <= 0) {
                    redirectAttributes.addFlashAttribute("errorMsg", "'" + prod.getProductName() + "' is currently out of stock!");
                    return "redirect:/products/" + productId;
                }
                int qty = (quantity != null && quantity > 0) ? quantity : 1;
                if (qty > availableStock) {
                    redirectAttributes.addFlashAttribute("errorMsg", "Only " + availableStock + " unit(s) left in stock for '" + prod.getProductName() + "'. Quantity adjusted to maximum available.");
                    qty = availableStock;
                }

                BigDecimal unitPrice = prod.getPrice();
                if (priceDelta != null && priceDelta.compareTo(BigDecimal.ZERO) > 0) {
                    unitPrice = unitPrice.add(priceDelta);
                }
                BigDecimal itemSubtotal = unitPrice.multiply(BigDecimal.valueOf(qty));

                String itemName = prod.getProductName();
                if (variant != null && !variant.isBlank()) {
                    itemName = itemName + " [" + variant + "]";
                }

                CartItemDto singleItem = CartItemDto.builder()
                        .productId(prod.getProductId())
                        .productName(itemName)
                        .productImage(prod.getImage())
                        .price(unitPrice)
                        .quantity(qty)
                        .subtotal(itemSubtotal)
                        .build();

                CartDto directCart = CartDto.builder()
                        .customerId(customerId)
                        .totalPrice(itemSubtotal)
                        .items(List.of(singleItem))
                        .build();

                model.addAttribute("cart", directCart);
                model.addAttribute("isDirectCheckout", true);
                model.addAttribute("directProductId", productId);
                model.addAttribute("directQuantity", qty);
                model.addAttribute("directVariant", variant);
                model.addAttribute("directPriceDelta", priceDelta);
            } catch (Exception e) {
                redirectAttributes.addFlashAttribute("errorMsg", "Unable to load product: " + e.getMessage());
                return "redirect:/products";
            }
        } else {
            // Cart Checkout (Full or Selected Items)
            try {
                ApiResponse<CartDto> cartResp = cartClient.getCart(customerId);
                if (cartResp == null || !cartResp.isSuccess() || cartResp.getData() == null ||
                        cartResp.getData().getItems() == null || cartResp.getData().getItems().isEmpty()) {
                    redirectAttributes.addFlashAttribute("errorMsg", "Your cart is empty! Add items before checkout.");
                    return "redirect:/cart";
                }

                CartDto fullCart = cartResp.getData();
                if (selectedProductIds != null && !selectedProductIds.isEmpty()) {
                    List<CartItemDto> filteredItems = fullCart.getItems().stream()
                            .filter(i -> selectedProductIds.contains(i.getProductId()))
                            .toList();
                    if (filteredItems.isEmpty()) {
                        redirectAttributes.addFlashAttribute("errorMsg", "None of the selected items were found in your cart.");
                        return "redirect:/cart";
                    }
                    BigDecimal selectedTotal = filteredItems.stream()
                            .map(CartItemDto::getSubtotal)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);

                    CartDto selectedCart = CartDto.builder()
                            .customerId(customerId)
                            .totalPrice(selectedTotal)
                            .items(filteredItems)
                            .build();

                    model.addAttribute("cart", selectedCart);
                    model.addAttribute("selectedProductIds", selectedProductIds);
                } else {
                    model.addAttribute("cart", fullCart);
                }
                model.addAttribute("isDirectCheckout", false);
            } catch (Exception e) {
                redirectAttributes.addFlashAttribute("errorMsg", "Unable to load cart: " + e.getMessage());
                return "redirect:/cart";
            }
        }

        // Fetch Addresses
        List<AddressDto> addresses = new ArrayList<>();
        try {
            ApiResponse<List<AddressDto>> addrResp = profileClient.getAddresses(customerId);
            if (addrResp != null && addrResp.isSuccess() && addrResp.getData() != null) {
                addresses = addrResp.getData();
            }
        } catch (Exception e) {
            log.warn("Failed to load user addresses: {}", e.getMessage());
        }
        model.addAttribute("addresses", addresses);
        model.addAttribute("newAddress", new AddressDto());

        // Fetch Wallet Balance
        try {
            ApiResponse<WalletDto> walletResp = walletClient.getWallet(customerId);
            if (walletResp != null && walletResp.isSuccess() && walletResp.getData() != null) {
                model.addAttribute("wallet", walletResp.getData());
            }
        } catch (Exception e) {
            log.warn("Failed to load wallet: {}", e.getMessage());
        }

        // Fetch Available Coupons for quick-select
        try {
            model.addAttribute("availableCoupons", couponService.getAvailableCoupons());
        } catch (Exception e) {
            model.addAttribute("availableCoupons", java.util.Collections.emptyList());
        }

        return "checkout";
    }

    @PostMapping("/address/add")
    public String addAddressDuringCheckout(
            @ModelAttribute("newAddress") AddressDto addressDto,
            @RequestParam(required = false) Long directProductId,
            @RequestParam(required = false) Integer directQuantity,
            @RequestParam(required = false) List<Long> selectedProductIds,
            RedirectAttributes redirectAttributes) {

        if (!sessionService.isLoggedIn()) {
            return "redirect:/login";
        }

        Long customerId = sessionService.getCurrentProfileId();
        try {
            ApiResponse<AddressDto> resp = profileClient.addAddress(customerId, addressDto);
            if (resp != null && resp.isSuccess()) {
                redirectAttributes.addFlashAttribute("successMsg", "Address added successfully!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to add address: " + e.getMessage());
        }
        String redirectUrl = "/checkout";
        if (directProductId != null) {
            redirectUrl += "?productId=" + directProductId + "&quantity=" + (directQuantity != null ? directQuantity : 1);
        } else if (selectedProductIds != null && !selectedProductIds.isEmpty()) {
            redirectUrl += "?selectedProductIds=" + String.join(",", selectedProductIds.stream().map(String::valueOf).toList());
        }
        return "redirect:" + redirectUrl;
    }

    @PostMapping("/place-order")
    public String placeOrder(
            @RequestParam(required = false) Long addressId,
            @RequestParam(required = false) String customAddress,
            @RequestParam String paymentMode,
            @RequestParam(required = false) Long directProductId,
            @RequestParam(required = false) Integer directQuantity,
            @RequestParam(required = false) String directVariant,
            @RequestParam(required = false) BigDecimal directPriceDelta,
            @RequestParam(required = false) List<Long> selectedProductIds,
            @RequestParam(required = false) String couponCode,
            RedirectAttributes redirectAttributes) {

        if (!sessionService.isLoggedIn()) {
            return "redirect:/login";
        }

        Long customerId = sessionService.getCurrentProfileId();
        try {
            OrderRequestDto orderReq = OrderRequestDto.builder()
                    .customerId(customerId)
                    .addressId(addressId)
                    .customShippingAddress(customAddress)
                    .paymentMode(paymentMode)
                    .directProductId(directProductId)
                    .directQuantity(directQuantity)
                    .directVariant(directVariant)
                    .directPriceDelta(directPriceDelta)
                    .selectedProductIds(selectedProductIds)
                    .couponCode(couponCode)
                    .build();

            ApiResponse<OrderDto> orderResp = orderClient.placeOrder(orderReq);
            if (orderResp != null && orderResp.isSuccess() && orderResp.getData() != null) {
                OrderDto placedOrder = orderResp.getData();
                redirectAttributes.addFlashAttribute("successMsg", "Order #" + placedOrder.getOrderId() + " placed successfully!");
                return "redirect:/order-success/" + placedOrder.getOrderId();
            } else {
                redirectAttributes.addFlashAttribute("errorMsg",
                        orderResp != null ? orderResp.getMessage() : "Payment or Order processing failed.");
                StringBuilder redirectUrl = new StringBuilder("/checkout");
                if (directProductId != null) {
                    redirectUrl.append("?productId=").append(directProductId).append("&quantity=").append(directQuantity);
                    if (directVariant != null && !directVariant.isBlank()) {
                        redirectUrl.append("&variant=").append(java.net.URLEncoder.encode(directVariant, java.nio.charset.StandardCharsets.UTF_8));
                    }
                    if (directPriceDelta != null) {
                        redirectUrl.append("&priceDelta=").append(directPriceDelta);
                    }
                } else if (selectedProductIds != null && !selectedProductIds.isEmpty()) {
                    redirectUrl.append("?selectedProductIds=").append(String.join(",", selectedProductIds.stream().map(String::valueOf).toList()));
                }
                return "redirect:" + redirectUrl.toString();
            }
        } catch (Exception e) {
            log.error("Order placement failed: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Order could not be placed: " + e.getMessage());
            StringBuilder redirectUrl = new StringBuilder("/checkout");
            if (directProductId != null) {
                redirectUrl.append("?productId=").append(directProductId).append("&quantity=").append(directQuantity);
                if (directVariant != null && !directVariant.isBlank()) {
                    redirectUrl.append("&variant=").append(java.net.URLEncoder.encode(directVariant, java.nio.charset.StandardCharsets.UTF_8));
                }
                if (directPriceDelta != null) {
                    redirectUrl.append("&priceDelta=").append(directPriceDelta);
                }
            } else if (selectedProductIds != null && !selectedProductIds.isEmpty()) {
                redirectUrl.append("?selectedProductIds=").append(String.join(",", selectedProductIds.stream().map(String::valueOf).toList()));
            }
            return "redirect:" + redirectUrl.toString();
        }
    }

    @GetMapping({"/order-success/{orderId}", "/order_success/{orderId}"})
    public String orderSuccess(@PathVariable Long orderId, Model model) {
        model.addAttribute("currentUser", sessionService.getCurrentUser());
        model.addAttribute("isLoggedIn", sessionService.isLoggedIn());

        try {
            ApiResponse<OrderDto> orderResp = orderClient.getOrderById(orderId);
            if (orderResp != null && orderResp.isSuccess() && orderResp.getData() != null) {
                model.addAttribute("order", orderResp.getData());
            }
        } catch (Exception e) {
            log.warn("Failed to fetch order details for success screen: {}", e.getMessage());
        }
        return "order-success";
    }

    @PostMapping("/apply-coupon")
    @ResponseBody
    public CouponService.CouponResult applyCoupon(
            @RequestParam String couponCode,
            @RequestParam BigDecimal subtotal) {
        Long customerId = sessionService.isLoggedIn() ? sessionService.getCurrentProfileId() : 0L;
        return couponService.applyCoupon(couponCode, subtotal, customerId);
    }
}
