package com.eshoppingzone.website.controller;

import com.eshoppingzone.website.client.OrderClient;
import com.eshoppingzone.website.client.ProductClient;
import com.eshoppingzone.website.client.ReviewClient;
import com.eshoppingzone.website.dto.*;
import com.eshoppingzone.website.service.WebSessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/merchant")
@RequiredArgsConstructor
public class MerchantWebController {

    private static final Logger log = LoggerFactory.getLogger(MerchantWebController.class);

    private final ProductClient productClient;
    private final ReviewClient reviewClient;
    private final OrderClient orderClient;
    private final WebSessionService sessionService;

    private boolean checkMerchantAccess(RedirectAttributes redirectAttributes) {
        if (!sessionService.isLoggedIn()) {
            redirectAttributes.addFlashAttribute("errorMsg", "Please log in as a Merchant.");
            return false;
        }
        UserSession user = sessionService.getCurrentUser();
        if (!user.isMerchant()) {
            redirectAttributes.addFlashAttribute("errorMsg", "Access Denied: Merchant account required.");
            return false;
        }
        return true;
    }

    @GetMapping
    public String merchantRootRedirect() {
        return "redirect:/merchant/dashboard";
    }

    // ==========================================
    // 1. MERCHANT DASHBOARD & ANALYTICS
    // ==========================================
    @GetMapping("/dashboard")
    public String merchantDashboard(Model model, RedirectAttributes redirectAttributes) {
        if (!checkMerchantAccess(redirectAttributes)) {
            return "redirect:/home";
        }

        model.addAttribute("currentUser", sessionService.getCurrentUser());
        model.addAttribute("isLoggedIn", true);

        List<ProductDto> products = new ArrayList<>();
        List<OrderDto> allOrders = new ArrayList<>();
        List<RefundResponse> returnRequests = new ArrayList<>();

        try {
            ApiResponse<List<ProductDto>> prodResp = productClient.getAllProducts(null);
            if (prodResp != null && prodResp.isSuccess() && prodResp.getData() != null) {
                products = prodResp.getData();
            }
        } catch (Exception e) {
            log.error("Failed to load merchant products: {}", e.getMessage());
        }

        try {
            ApiResponse<List<OrderDto>> orderResp = orderClient.getAllOrders(null);
            if (orderResp != null && orderResp.isSuccess() && orderResp.getData() != null) {
                allOrders = orderResp.getData();
            }
        } catch (Exception e) {
            log.error("Failed to load merchant orders: {}", e.getMessage());
        }

        try {
            ApiResponse<List<RefundResponse>> refResp = orderClient.getAllRefundRequests();
            if (refResp != null && refResp.isSuccess() && refResp.getData() != null) {
                returnRequests = refResp.getData();
            }
        } catch (Exception e) {
            log.error("Failed to load return requests: {}", e.getMessage());
        }

        // Metrics Calculation
        long totalOrders = allOrders.size();

        long pendingOrdersCount = allOrders.stream()
                .filter(o -> "CREATED".equalsIgnoreCase(o.getOrderStatus()) || "CONFIRMED".equalsIgnoreCase(o.getOrderStatus()) || "PROCESSING".equalsIgnoreCase(o.getOrderStatus()))
                .count();

        long completedOrdersCount = allOrders.stream()
                .filter(o -> "DELIVERED".equalsIgnoreCase(o.getOrderStatus()))
                .count();

        long cancelledOrdersCount = allOrders.stream()
                .filter(o -> "CANCELLED".equalsIgnoreCase(o.getOrderStatus()))
                .count();

        // Total sales (units sold)
        int totalSalesUnits = allOrders.stream()
                .filter(o -> !"CANCELLED".equalsIgnoreCase(o.getOrderStatus()))
                .mapToInt(o -> o.getTotalQuantity() != null ? o.getTotalQuantity() : 0)
                .sum();

        // Total revenue (₹)
        BigDecimal totalRevenue = allOrders.stream()
                .filter(o -> !"CANCELLED".equalsIgnoreCase(o.getOrderStatus()))
                .map(OrderDto::getAmountPaid)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Low stock products (< 10 or <= 0)
        List<ProductDto> lowStockProducts = products.stream()
                .filter(p -> p.getStockQuantity() == null || p.getStockQuantity() < 10)
                .sorted(Comparator.comparingInt(p -> p.getStockQuantity() != null ? p.getStockQuantity() : 0))
                .collect(Collectors.toList());

        // Product Performance Leaderboard
        Map<Long, Integer> productUnitsSoldMap = new HashMap<>();
        Map<Long, BigDecimal> productRevenueMap = new HashMap<>();

        for (OrderDto order : allOrders) {
            if (!"CANCELLED".equalsIgnoreCase(order.getOrderStatus()) && order.getOrderItems() != null) {
                for (OrderItemDto item : order.getOrderItems()) {
                    if (item.getProductId() != null) {
                        int q = item.getQuantity() != null ? item.getQuantity() : 1;
                        BigDecimal sub = item.getSubtotal() != null ? item.getSubtotal() : BigDecimal.ZERO;
                        productUnitsSoldMap.put(item.getProductId(), productUnitsSoldMap.getOrDefault(item.getProductId(), 0) + q);
                        productRevenueMap.put(item.getProductId(), productRevenueMap.getOrDefault(item.getProductId(), BigDecimal.ZERO).add(sub));
                    }
                }
            }
        }

        List<ProductPerformanceDto> performanceList = new ArrayList<>();
        for (ProductDto p : products) {
            int units = productUnitsSoldMap.getOrDefault(p.getProductId(), 0);
            BigDecimal rev = productRevenueMap.getOrDefault(p.getProductId(), BigDecimal.ZERO);
            
            // Ratings info
            double avgRating = 4.5;
            long revCount = 12;
            try {
                ApiResponse<ProductRatingSummaryDto> ratingResp = reviewClient.getRatingSummary(p.getProductId());
                if (ratingResp != null && ratingResp.isSuccess() && ratingResp.getData() != null) {
                    if (ratingResp.getData().getAverageRating() != null) {
                        avgRating = ratingResp.getData().getAverageRating();
                    }
                    if (ratingResp.getData().getTotalReviews() != null) {
                        revCount = ratingResp.getData().getTotalReviews();
                    }
                }
            } catch (Exception ignored) {}

            performanceList.add(ProductPerformanceDto.builder()
                    .productId(p.getProductId())
                    .productName(p.getProductName())
                    .category(p.getCategory())
                    .price(p.getPrice())
                    .stockQuantity(p.getStockQuantity() != null ? p.getStockQuantity() : 0)
                    .image(p.getImage())
                    .unitsSold(units)
                    .totalRevenue(rev)
                    .averageRating(avgRating)
                    .reviewCount(revCount)
                    .build());
        }

        performanceList.sort((a, b) -> Integer.compare(b.getUnitsSold(), a.getUnitsSold()));

        // Recent Orders (Top 5)
        List<OrderDto> recentOrders = allOrders.stream()
                .sorted((a, b) -> b.getOrderDate().compareTo(a.getOrderDate()))
                .limit(5)
                .collect(Collectors.toList());

        long pendingReturnsCount = returnRequests.stream()
                .filter(r -> "PENDING".equalsIgnoreCase(r.getStatus()) || "APPROVED".equalsIgnoreCase(r.getStatus()) || "RETURN_RECEIVED".equalsIgnoreCase(r.getStatus()))
                .count();

        model.addAttribute("totalProducts", products.size());
        model.addAttribute("totalOrders", totalOrders);
        model.addAttribute("totalSalesUnits", totalSalesUnits);
        model.addAttribute("totalRevenue", totalRevenue);
        model.addAttribute("pendingOrdersCount", pendingOrdersCount);
        model.addAttribute("completedOrdersCount", completedOrdersCount);
        model.addAttribute("cancelledOrdersCount", cancelledOrdersCount);
        model.addAttribute("pendingReturnsCount", pendingReturnsCount);
        model.addAttribute("lowStockProducts", lowStockProducts);
        model.addAttribute("productPerformance", performanceList);
        model.addAttribute("recentOrders", recentOrders);

        return "merchant-dashboard";
    }

    // ==========================================
    // 2. MERCHANT ORDER MANAGEMENT
    // ==========================================
    @GetMapping("/orders")
    public String merchantOrders(
            @RequestParam(required = false, defaultValue = "ALL") String tab,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "15") int size,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (!checkMerchantAccess(redirectAttributes)) {
            return "redirect:/home";
        }

        model.addAttribute("currentUser", sessionService.getCurrentUser());
        model.addAttribute("isLoggedIn", true);
        model.addAttribute("currentTab", tab.toUpperCase());

        List<OrderDto> allOrders = new ArrayList<>();
        try {
            ApiResponse<List<OrderDto>> resp = orderClient.getAllOrders(null);
            if (resp != null && resp.isSuccess() && resp.getData() != null) {
                allOrders = resp.getData();
            }
        } catch (Exception e) {
            log.error("Failed to fetch merchant orders: {}", e.getMessage());
            model.addAttribute("errorMsg", "Order service unavailable.");
        }

        // Tab counts
        long countAll = allOrders.size();
        long countPending = allOrders.stream()
                .filter(o -> "CREATED".equalsIgnoreCase(o.getOrderStatus()) || "CONFIRMED".equalsIgnoreCase(o.getOrderStatus()))
                .count();
        long countProcessing = allOrders.stream()
                .filter(o -> "PROCESSING".equalsIgnoreCase(o.getOrderStatus()) || "PACKED".equalsIgnoreCase(o.getOrderStatus()))
                .count();
        long countReadyPickup = allOrders.stream()
                .filter(o -> "READY_FOR_PICKUP".equalsIgnoreCase(o.getOrderStatus()) || "SHIPPED".equalsIgnoreCase(o.getOrderStatus()) || "OUT_FOR_DELIVERY".equalsIgnoreCase(o.getOrderStatus()))
                .count();
        long countCompleted = allOrders.stream()
                .filter(o -> "DELIVERED".equalsIgnoreCase(o.getOrderStatus()))
                .count();
        long countCancelled = allOrders.stream()
                .filter(o -> "CANCELLED".equalsIgnoreCase(o.getOrderStatus()))
                .count();

        // Filter based on active tab
        List<OrderDto> filtered = allOrders.stream().filter(o -> {
            String s = o.getOrderStatus() != null ? o.getOrderStatus().toUpperCase() : "";
            switch (tab.toUpperCase()) {
                case "PENDING":
                    return "CREATED".equals(s) || "CONFIRMED".equals(s);
                case "PROCESSING":
                    return "PROCESSING".equals(s) || "PACKED".equals(s);
                case "READY_FOR_PICKUP":
                    return "READY_FOR_PICKUP".equals(s) || "SHIPPED".equals(s) || "OUT_FOR_DELIVERY".equals(s);
                case "COMPLETED":
                    return "DELIVERED".equals(s);
                case "CANCELLED":
                    return "CANCELLED".equals(s);
                case "ALL":
                default:
                    return true;
            }
        }).sorted((a, b) -> b.getOrderDate().compareTo(a.getOrderDate()))
          .collect(Collectors.toList());

        PagedResponse<OrderDto> pagedOrders = PagedResponse.of(filtered, page, size);

        model.addAttribute("pagedOrders", pagedOrders);
        model.addAttribute("orders", pagedOrders.getContent());
        model.addAttribute("countAll", countAll);
        model.addAttribute("countPending", countPending);
        model.addAttribute("countProcessing", countProcessing);
        model.addAttribute("countReadyPickup", countReadyPickup);
        model.addAttribute("countCompleted", countCompleted);
        model.addAttribute("countCancelled", countCancelled);

        return "merchant-orders";
    }

    @GetMapping("/orders/completed")
    public String merchantCompletedOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "15") int size,
            Model model,
            RedirectAttributes redirectAttributes) {
        return merchantOrders("COMPLETED", page, size, model, redirectAttributes);
    }

    @GetMapping("/orders/cancelled")
    public String merchantCancelledOrders(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "15") int size,
            Model model,
            RedirectAttributes redirectAttributes) {
        return merchantOrders("CANCELLED", page, size, model, redirectAttributes);
    }

    @GetMapping("/orders/{id}")
    public String merchantOrderDetails(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (!checkMerchantAccess(redirectAttributes)) {
            return "redirect:/home";
        }

        model.addAttribute("currentUser", sessionService.getCurrentUser());
        model.addAttribute("isLoggedIn", true);

        try {
            ApiResponse<OrderDto> resp = orderClient.getOrderById(id);
            if (resp != null && resp.isSuccess() && resp.getData() != null) {
                model.addAttribute("order", resp.getData());
                return "merchant-order-details";
            }
        } catch (Exception e) {
            log.error("Failed to load merchant order details for #{}: {}", id, e.getMessage());
        }

        redirectAttributes.addFlashAttribute("errorMsg", "Order #" + id + " not found.");
        return "redirect:/merchant/orders";
    }

    @PostMapping("/orders/{id}/action")
    public String handleOrderAction(
            @PathVariable Long id,
            @RequestParam String action,
            @RequestParam(required = false) String reason,
            @RequestParam(required = false) String returnUrl,
            RedirectAttributes redirectAttributes) {
        if (!checkMerchantAccess(redirectAttributes)) {
            return "redirect:/home";
        }

        String targetStatus;
        String actionName;

        switch (action.toUpperCase()) {
            case "ACCEPT":
            case "PROCESS":
                targetStatus = "PROCESSING";
                actionName = "accepted and set to Processing";
                break;
            case "PACK":
                targetStatus = "PACKED";
                actionName = "marked as Packed";
                break;
            case "READY_FOR_PICKUP":
                targetStatus = "READY_FOR_PICKUP";
                actionName = "marked Ready for Delivery Agent Pickup";
                break;
            case "REJECT":
            case "CANCEL":
                targetStatus = "CANCELLED";
                actionName = "rejected with reason: " + (reason != null && !reason.isBlank() ? reason : "Out of stock / Merchant rejected");
                break;
            default:
                redirectAttributes.addFlashAttribute("errorMsg", "Invalid order action: " + action);
                return "redirect:" + (returnUrl != null && !returnUrl.isBlank() ? returnUrl : "/merchant/orders");
        }

        try {
            OrderStatusUpdateDto req = OrderStatusUpdateDto.builder()
                    .orderStatus(targetStatus)
                    .remarks(reason != null && !reason.isBlank() ? reason : "Updated by Merchant (" + action + ")")
                    .build();

            ApiResponse<OrderDto> resp = orderClient.updateOrderStatus(id, req);
            if (resp != null && resp.isSuccess()) {
                redirectAttributes.addFlashAttribute("successMsg", "Order #" + id + " " + actionName + " successfully!");
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", resp != null ? resp.getMessage() : "Failed to update order status.");
            }
        } catch (Exception e) {
            log.error("Failed to execute merchant order action: {}", e.getMessage());
            String cleanMsg = extractCleanErrorMessage(e);
            redirectAttributes.addFlashAttribute("errorMsg", "Order action failed: " + cleanMsg);
        }

        return "redirect:" + (returnUrl != null && !returnUrl.isBlank() ? returnUrl : "/merchant/orders");
    }

    private String extractCleanErrorMessage(Exception e) {
        String msg = e.getMessage();
        if (msg != null && msg.contains("\"message\":\"")) {
            int start = msg.indexOf("\"message\":\"") + 11;
            int end = msg.indexOf("\"", start);
            if (end > start) {
                return msg.substring(start, end);
            }
        }
        return msg != null ? msg : "Operation failed.";
    }

    // ==========================================
    // 3. MERCHANT RETURNS & RESTOCK
    // ==========================================
    @GetMapping("/returns")
    public String merchantReturns(
            @RequestParam(required = false, defaultValue = "ALL") String tab,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "15") int size,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (!checkMerchantAccess(redirectAttributes)) {
            return "redirect:/home";
        }

        String currentTab = tab != null ? tab.trim().toUpperCase() : "ALL";
        model.addAttribute("currentUser", sessionService.getCurrentUser());
        model.addAttribute("isLoggedIn", true);
        model.addAttribute("activeTab", currentTab);
        model.addAttribute("currentTab", currentTab);

        List<RefundResponse> returnRequests = new ArrayList<>();
        try {
            ApiResponse<List<RefundResponse>> resp = orderClient.getAllRefundRequests();
            if (resp != null && resp.isSuccess() && resp.getData() != null) {
                returnRequests = resp.getData();
            }
        } catch (Exception e) {
            log.error("Failed to fetch returns: {}", e.getMessage());
            model.addAttribute("errorMsg", "Returns service unavailable.");
        }

        long countAll = returnRequests.size();
        long countRequested = returnRequests.stream().filter(r -> "REQUESTED".equalsIgnoreCase(r.getStatus()) || "PENDING".equalsIgnoreCase(r.getStatus())).count();
        long countLogistics = returnRequests.stream().filter(r -> {
            String s = r.getStatus() != null ? r.getStatus().toUpperCase() : "";
            return "APPROVED".equals(s) || "PICKUP_PENDING".equals(s) || "PICKED_UP".equals(s) || "IN_TRANSIT".equals(s);
        }).count();
        long countInspection = returnRequests.stream().filter(r -> {
            String s = r.getStatus() != null ? r.getStatus().toUpperCase() : "";
            return "RECEIVED_AT_HUB".equals(s) || "RETURN_RECEIVED".equals(s) || "UNDER_INSPECTION".equals(s);
        }).count();
        long countCompleted = returnRequests.stream().filter(r -> {
            String s = r.getStatus() != null ? r.getStatus().toUpperCase() : "";
            return "COMPLETED".equals(s) || "REFUNDED".equals(s) || "RETURN_ACCEPTED".equals(s);
        }).count();
        long countRejected = returnRequests.stream().filter(r -> "REJECTED".equalsIgnoreCase(r.getStatus()) || "RETURN_REJECTED".equalsIgnoreCase(r.getStatus())).count();

        List<RefundResponse> filtered = returnRequests.stream().filter(r -> {
            String s = r.getStatus() != null ? r.getStatus().trim().toUpperCase() : "";
            switch (currentTab) {
                case "REQUESTED":
                case "PENDING":
                    return "REQUESTED".equals(s) || "PENDING".equals(s);
                case "LOGISTICS":
                case "PICKUP":
                    return "APPROVED".equals(s) || "PICKUP_PENDING".equals(s) || "PICKED_UP".equals(s) || "IN_TRANSIT".equals(s);
                case "INSPECTION":
                case "HUB":
                    return "RECEIVED_AT_HUB".equals(s) || "RETURN_RECEIVED".equals(s) || "UNDER_INSPECTION".equals(s);
                case "COMPLETED":
                case "APPROVED":
                case "REFUNDED":
                    return "COMPLETED".equals(s) || "REFUNDED".equals(s) || "RETURN_ACCEPTED".equals(s);
                case "REJECTED":
                    return "REJECTED".equals(s) || "RETURN_REJECTED".equals(s);
                case "ALL":
                default:
                    return true;
            }
        }).sorted((a, b) -> {
            if (a.getRequestedAt() == null && b.getRequestedAt() == null) return 0;
            if (a.getRequestedAt() == null) return 1;
            if (b.getRequestedAt() == null) return -1;
            return b.getRequestedAt().compareTo(a.getRequestedAt());
        }).collect(Collectors.toList());

        PagedResponse<RefundResponse> pagedReturns = PagedResponse.of(filtered, page, size);

        model.addAttribute("pagedReturns", pagedReturns);
        model.addAttribute("returns", pagedReturns.getContent());
        model.addAttribute("countAll", countAll);
        model.addAttribute("countRequested", countRequested);
        model.addAttribute("countPending", countRequested);
        model.addAttribute("countLogistics", countLogistics);
        model.addAttribute("countInspection", countInspection);
        model.addAttribute("countApproved", countCompleted);
        model.addAttribute("countCompleted", countCompleted);
        model.addAttribute("countRejected", countRejected);

        return "merchant-returns";
    }

    @PostMapping({"/returns/{id}/action", "/returns/{id}/process"})
    public String handleReturnAction(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "APPROVE") String action,
            @RequestParam(required = false) String remarks,
            @RequestParam(required = false) String adminNotes,
            RedirectAttributes redirectAttributes) {
        if (!checkMerchantAccess(redirectAttributes)) {
            return "redirect:/home";
        }

        String note = (adminNotes != null && !adminNotes.isBlank()) ? adminNotes.trim()
                : (remarks != null && !remarks.isBlank()) ? remarks.trim()
                : "Processed by Merchant Store";

        String actionUpper = action != null ? action.trim().toUpperCase() : "APPROVE";
        String actionDescription;
        String apiAction;

        switch (actionUpper) {
            case "APPROVE":
            case "APPROVED":
            case "APPROVE_PICKUP":
                apiAction = "APPROVE";
                actionDescription = "approved for reverse logistics doorstep pickup";
                break;
            case "PICKED_UP":
            case "PICKUP":
                apiAction = "PICKED_UP";
                actionDescription = "marked as Picked Up from customer";
                break;
            case "IN_TRANSIT":
                apiAction = "IN_TRANSIT";
                actionDescription = "marked In Transit to warehouse hub";
                break;
            case "RECEIVE_HUB":
            case "RECEIVED_AT_HUB":
            case "RECEIVE":
            case "RECEIVED":
                apiAction = "RECEIVE_HUB";
                actionDescription = "marked as Received at Merchant Warehouse Hub";
                break;
            case "START_INSPECTION":
            case "INSPECT":
            case "UNDER_INSPECTION":
                apiAction = "START_INSPECTION";
                actionDescription = "moved to Under Quality Inspection";
                break;
            case "ACCEPT_AND_REFUND":
            case "ACCEPT_RETURN":
            case "RETURN_ACCEPTED":
            case "RESTOCK":
            case "RESTOCKED":
            case "COMPLETED":
                apiAction = "ACCEPT_AND_REFUND";
                actionDescription = "accepted, stock restocked, and ₹ refund credited to customer wallet";
                break;
            case "REJECT":
            case "REJECTED":
            case "DECLINE":
            case "DECLINED":
                apiAction = "REJECT";
                actionDescription = "rejected";
                break;
            default:
                apiAction = actionUpper;
                actionDescription = "updated";
                break;
        }

        try {
            ProcessRefundRequest req = ProcessRefundRequest.builder()
                    .action(apiAction)
                    .adminNotes(note)
                    .build();

            ApiResponse<RefundResponse> resp = orderClient.processRefund(id, req);
            if (resp != null && resp.isSuccess()) {
                redirectAttributes.addFlashAttribute("successMsg", "Return claim #" + id + " has been " + actionDescription + " successfully!");
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", resp != null ? resp.getMessage() : "Failed to process return claim.");
            }
        } catch (Exception e) {
            log.error("Failed to execute return action on refund #{}: {}", id, e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Return processing failed: " + e.getMessage());
        }

        return "redirect:/merchant/returns";
    }

    // ==========================================
    // 4. QUICK PRODUCT RESTOCK
    // ==========================================
    @PostMapping("/products/{id}/restock")
    public String quickRestockProduct(
            @PathVariable Long id,
            @RequestParam(defaultValue = "10") Integer quantity,
            @RequestParam(defaultValue = "/merchant/dashboard") String returnUrl,
            RedirectAttributes redirectAttributes) {
        if (!checkMerchantAccess(redirectAttributes)) {
            return "redirect:/home";
        }

        try {
            ApiResponse<ProductDto> resp = productClient.addStock(id, quantity);
            if (resp != null && resp.isSuccess()) {
                redirectAttributes.addFlashAttribute("successMsg", "Restocked +" + quantity + " units for product #" + id + " successfully!");
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", "Failed to restock product.");
            }
        } catch (Exception e) {
            log.error("Restock failed: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Restock error: " + e.getMessage());
        }

        return "redirect:" + returnUrl;
    }

    // ==========================================
    // 5. EXISTING PRODUCT CATALOG MANAGEMENT
    // ==========================================
    @GetMapping("/products")
    public String merchantProducts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model, 
            RedirectAttributes redirectAttributes) {
        if (!checkMerchantAccess(redirectAttributes)) {
            return "redirect:/home";
        }

        model.addAttribute("currentUser", sessionService.getCurrentUser());
        model.addAttribute("isLoggedIn", true);

        List<ProductDto> products = new ArrayList<>();
        long inStockCount = 0;
        long lowStockCount = 0;
        long outOfStockCount = 0;

        try {
            ApiResponse<List<ProductDto>> response = productClient.getAllProductsMerchant(null, null);
            if (response != null && response.isSuccess() && response.getData() != null) {
                products = response.getData();

                inStockCount = products.stream()
                        .filter(p -> p.getStockQuantity() != null && p.getStockQuantity() >= 10)
                        .count();

                lowStockCount = products.stream()
                        .filter(p -> p.getStockQuantity() != null && p.getStockQuantity() > 0 && p.getStockQuantity() < 10)
                        .count();

                outOfStockCount = products.stream()
                        .filter(p -> p.getStockQuantity() == null || p.getStockQuantity() <= 0)
                        .count();
            }
        } catch (Exception e) {
            log.error("Failed to load products for merchant dashboard: {}", e.getMessage());
            model.addAttribute("errorMsg", "Product service unavailable.");
        }

        PagedResponse<ProductDto> pagedProducts = PagedResponse.of(products, page, size);

        model.addAttribute("pagedProducts", pagedProducts);
        model.addAttribute("products", pagedProducts.getContent());
        model.addAttribute("totalProducts", products.size());
        model.addAttribute("inStockCount", inStockCount);
        model.addAttribute("lowStockCount", lowStockCount);
        model.addAttribute("outOfStockCount", outOfStockCount);
        return "merchant-products";
    }

    @GetMapping("/products/add")
    public String addProductForm(Model model, RedirectAttributes redirectAttributes) {
        if (!checkMerchantAccess(redirectAttributes)) {
            return "redirect:/home";
        }
        ProductRequestDto emptyDto = new ProductRequestDto();
        emptyDto.setStockQuantity(25);
        emptyDto.setCategory("Electronics");
        emptyDto.setRating(4.5);
        emptyDto.setManufacturer("EShoppingZone Verified");

        model.addAttribute("currentUser", sessionService.getCurrentUser());
        model.addAttribute("isLoggedIn", true);
        model.addAttribute("product", emptyDto);
        model.addAttribute("productRequest", emptyDto);
        model.addAttribute("isEdit", false);
        return "merchant-product-form";
    }

    @PostMapping("/products/add")
    public String addProduct(
            @Valid @ModelAttribute("product") ProductRequestDto request,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (!checkMerchantAccess(redirectAttributes)) {
            return "redirect:/home";
        }

        // Apply sensible defaults if optional fields are empty
        if (request.getManufacturer() == null || request.getManufacturer().isBlank()) {
            request.setManufacturer("EShoppingZone Verified");
        }
        if (request.getImage() == null || request.getImage().isBlank()) {
            request.setImage("https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=600&auto=format&fit=crop&q=80");
        }
        if (request.getRating() == null) {
            request.setRating(4.5);
        }
        if (request.getStockQuantity() == null) {
            request.setStockQuantity(10);
        }

        if (result.hasErrors()) {
            model.addAttribute("currentUser", sessionService.getCurrentUser());
            model.addAttribute("isLoggedIn", true);
            model.addAttribute("productRequest", request);
            model.addAttribute("isEdit", false);
            return "merchant-product-form";
        }

        try {
            ApiResponse<ProductDto> response = productClient.addProduct(request);
            if (response != null && response.isSuccess()) {
                redirectAttributes.addFlashAttribute("successMsg", "Product '" + request.getProductName() + "' submitted successfully! It is currently PENDING Admin approval before appearing on the public store catalog.");
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", response != null ? response.getMessage() : "Failed to add product");
            }
        } catch (Exception e) {
            log.error("Failed to add product: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to add product: " + e.getMessage());
        }
        return "redirect:/merchant/products";
    }

    @PostMapping("/products/save")
    public String saveProductAlias(
            @RequestParam(value = "productId", required = false) Long productId,
            @Valid @ModelAttribute("product") ProductRequestDto request,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (productId != null && productId > 0) {
            return editProduct(productId, request, result, model, redirectAttributes);
        } else {
            return addProduct(request, result, model, redirectAttributes);
        }
    }

    @GetMapping("/products/edit/{id}")
    public String editProductForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        if (!checkMerchantAccess(redirectAttributes)) {
            return "redirect:/home";
        }
        try {
            ApiResponse<ProductDto> response = productClient.getProductById(id);
            if (response != null && response.isSuccess() && response.getData() != null) {
                ProductDto product = response.getData();
                ProductRequestDto requestDto = ProductRequestDto.builder()
                        .productName(product.getProductName())
                        .productType(product.getProductType())
                        .category(product.getCategory())
                        .manufacturer(product.getManufacturer() != null ? product.getManufacturer() : "EShoppingZone Verified")
                        .price(product.getPrice())
                        .stockQuantity(product.getStockQuantity() != null ? product.getStockQuantity() : 0)
                        .description(product.getDescription())
                        .image(product.getImage())
                        .specification(product.getSpecification())
                        .rating(product.getRating() != null ? product.getRating() : 4.5)
                        .build();

                model.addAttribute("product", requestDto);
                model.addAttribute("productRequest", requestDto);
                model.addAttribute("productId", id);
                model.addAttribute("isEdit", true);
                model.addAttribute("currentUser", sessionService.getCurrentUser());
                model.addAttribute("isLoggedIn", true);
                return "merchant-product-form";
            }
        } catch (Exception e) {
            log.error("Failed to load product for editing: {}", e.getMessage());
        }
        redirectAttributes.addFlashAttribute("errorMsg", "Product not found");
        return "redirect:/merchant/products";
    }

    @PostMapping("/products/edit/{id}")
    public String editProduct(
            @PathVariable Long id,
            @Valid @ModelAttribute("product") ProductRequestDto request,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (!checkMerchantAccess(redirectAttributes)) {
            return "redirect:/home";
        }

        if (request.getManufacturer() == null || request.getManufacturer().isBlank()) {
            request.setManufacturer("EShoppingZone Verified");
        }
        if (request.getImage() == null || request.getImage().isBlank()) {
            request.setImage("https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=600&auto=format&fit=crop&q=80");
        }
        if (request.getRating() == null) {
            request.setRating(4.5);
        }

        if (result.hasErrors()) {
            model.addAttribute("productId", id);
            model.addAttribute("isEdit", true);
            model.addAttribute("currentUser", sessionService.getCurrentUser());
            model.addAttribute("isLoggedIn", true);
            model.addAttribute("productRequest", request);
            return "merchant-product-form";
        }

        try {
            ApiResponse<ProductDto> response = productClient.updateProduct(id, request);
            if (response != null && response.isSuccess()) {
                redirectAttributes.addFlashAttribute("successMsg", "Product updated successfully!");
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", response != null ? response.getMessage() : "Failed to update product");
            }
        } catch (Exception e) {
            log.error("Failed to update product: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to update product: " + e.getMessage());
        }
        return "redirect:/merchant/products";
    }

    @PostMapping("/products/delete/{id}")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (!checkMerchantAccess(redirectAttributes)) {
            return "redirect:/home";
        }
        try {
            ApiResponse<Void> response = productClient.deleteProduct(id);
            if (response != null && response.isSuccess()) {
                redirectAttributes.addFlashAttribute("successMsg", "Product deleted successfully!");
            } else {
                redirectAttributes.addFlashAttribute("errorMsg", response != null ? response.getMessage() : "Failed to delete product");
            }
        } catch (Exception e) {
            log.error("Failed to delete product: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", "Failed to delete product: " + e.getMessage());
        }
        return "redirect:/merchant/products";
    }
}
