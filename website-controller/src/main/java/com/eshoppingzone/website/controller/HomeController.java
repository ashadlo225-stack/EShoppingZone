package com.eshoppingzone.website.controller;

import com.eshoppingzone.website.client.OrderClient;
import com.eshoppingzone.website.client.ProductClient;
import com.eshoppingzone.website.client.ReviewClient;
import com.eshoppingzone.website.dto.ApiResponse;
import com.eshoppingzone.website.dto.OrderDto;
import com.eshoppingzone.website.dto.ProductDto;
import com.eshoppingzone.website.service.WebSessionService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private static final Logger log = LoggerFactory.getLogger(HomeController.class);

    private final ProductClient productClient;
    private final ReviewClient reviewClient;
    private final OrderClient orderClient;
    private final WebSessionService sessionService;

    private void addCommonAttributes(Model model) {
        model.addAttribute("currentUser", sessionService.getCurrentUser());
        model.addAttribute("isLoggedIn", sessionService.isLoggedIn());
        try {
            ApiResponse<List<String>> categoriesResp = productClient.getAllCategories();
            model.addAttribute("categories", (categoriesResp != null && categoriesResp.isSuccess()) ? categoriesResp.getData() : new ArrayList<>());
        } catch (Exception e) {
            model.addAttribute("categories", new ArrayList<>());
        }
    }

    @GetMapping({"/", "/home"})
    public String home() {
        if (sessionService.isLoggedIn() && sessionService.getCurrentUser() != null) {
            if (sessionService.getCurrentUser().isAdmin()) {
                return "redirect:/admin";
            }
            if (sessionService.getCurrentUser().isDeliveryAgent()) {
                return "redirect:/delivery/pickups";
            }
            if (sessionService.getCurrentUser().isMerchant()) {
                return "redirect:/merchant/products";
            }
        }
        return "redirect:/products";
    }

    @GetMapping("/products")
    public String products(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String sortBy,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size,
            Model model) {
        addCommonAttributes(model);

        List<ProductDto> products = new ArrayList<>();
        try {
            if (category != null && !category.isBlank()) {
                ApiResponse<List<ProductDto>> response = productClient.getProductsByCategory(category);
                if (response != null && response.isSuccess()) products = response.getData();
            } else {
                ApiResponse<List<ProductDto>> response = productClient.getAllProducts(search);
                if (response != null && response.isSuccess()) products = response.getData();
            }

            // Client-side sorting simulation
            if ("price_asc".equalsIgnoreCase(sortBy)) {
                products.sort((a, b) -> a.getPrice().compareTo(b.getPrice()));
            } else if ("price_desc".equalsIgnoreCase(sortBy)) {
                products.sort((a, b) -> b.getPrice().compareTo(a.getPrice()));
            } else if ("rating".equalsIgnoreCase(sortBy)) {
                products.sort((a, b) -> Double.compare(b.getRating() != null ? b.getRating() : 0, a.getRating() != null ? a.getRating() : 0));
            }
        } catch (Exception e) {
            log.error("Product search failed: {}", e.getMessage());
            model.addAttribute("errorMsg", "Failed to retrieve products. Please try again.");
        }

        com.eshoppingzone.website.dto.PagedResponse<ProductDto> pagedProducts = 
                com.eshoppingzone.website.dto.PagedResponse.of(products, page, size);

        model.addAttribute("pagedProducts", pagedProducts);
        model.addAttribute("products", pagedProducts.getContent());
        model.addAttribute("searchQuery", search);
        model.addAttribute("selectedCategory", category);
        model.addAttribute("sortBy", sortBy);
        return "products";
    }

    @GetMapping("/products/{id}")
    public String productDetails(@PathVariable Long id, Model model) {
        addCommonAttributes(model);
        try {
            ApiResponse<ProductDto> response = productClient.getProductById(id);
            if (response != null && response.isSuccess() && response.getData() != null) {
                model.addAttribute("product", response.getData());

                // Fetch reviews and rating summary
                try {
                    ApiResponse<List<com.eshoppingzone.website.dto.ReviewDto>> reviewsResp = reviewClient.getReviewsByProduct(id);
                    model.addAttribute("reviews", (reviewsResp != null && reviewsResp.isSuccess() && reviewsResp.getData() != null) 
                            ? reviewsResp.getData() 
                            : new ArrayList<>());

                    ApiResponse<com.eshoppingzone.website.dto.ProductRatingSummaryDto> summaryResp = reviewClient.getRatingSummary(id);
                    model.addAttribute("ratingSummary", (summaryResp != null && summaryResp.isSuccess() && summaryResp.getData() != null)
                            ? summaryResp.getData()
                            : com.eshoppingzone.website.dto.ProductRatingSummaryDto.builder()
                                    .productId(id)
                                    .averageRating(response.getData().getRating() != null ? response.getData().getRating() : 0.0)
                                    .totalReviews(0L)
                                    .build());
                } catch (Exception e) {
                    log.warn("Reviews service notice for product {}: {}", id, e.getMessage());
                    model.addAttribute("reviews", new ArrayList<>());
                }

                return "product-details";
            }
        } catch (Exception e) {
            log.error("Failed to load product details for ID {}: {}", id, e.getMessage());
        }
        model.addAttribute("errorMsg", "Product not found or service unavailable.");
        return "error";
    }

    @GetMapping({"/order-success/{orderId}", "/order_success/{orderId}"})
    public String orderSuccess(@PathVariable Long orderId, Model model) {
        addCommonAttributes(model);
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
}
