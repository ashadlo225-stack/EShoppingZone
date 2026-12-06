package com.eshoppingzone.website.controller;

import com.eshoppingzone.website.client.NotificationClient;
import com.eshoppingzone.website.client.OrderClient;
import com.eshoppingzone.website.client.WalletClient;
import com.eshoppingzone.website.dto.*;
import com.eshoppingzone.website.service.WebSessionService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequiredArgsConstructor
public class NotificationWebController {

    private static final Logger log = LoggerFactory.getLogger(NotificationWebController.class);

    private final OrderClient orderClient;
    private final WalletClient walletClient;
    private final NotificationClient notificationClient;
    private final WebSessionService sessionService;

    /** Notifications persisted by notification-service; empty when the service is down or has none yet. */
    private List<NotificationItemDto> fetchStoredNotifications(Long userId) {
        try {
            ApiResponse<List<StoredNotificationDto>> resp = notificationClient.getForUser(userId, false);
            if (resp == null || !resp.isSuccess() || resp.getData() == null) {
                return Collections.emptyList();
            }
            return resp.getData().stream().map(n -> {
                boolean wallet = "WALLET".equals(n.getType()) || "PAYMENT".equals(n.getType());
                return NotificationItemDto.builder()
                        .id("n_" + n.getNotificationId())
                        .title(n.getTitle())
                        .message(n.getMessage())
                        .type(wallet ? "WALLET" : "ORDER")
                        .icon(wallet ? "💳" : "📦")
                        .timeAgo(wallet ? "Payment" : "Order Update")
                        .link(n.getLink() != null ? n.getLink() : "/orders")
                        .unread(!n.isRead())
                        .createdAt(n.getCreatedAt() != null ? n.getCreatedAt().toString() : LocalDateTime.now().toString())
                        .build();
            }).collect(Collectors.toList());
        } catch (Exception e) {
            log.warn("Notification service unavailable, falling back to derived notifications: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    private List<NotificationItemDto> fetchAllNotificationsForCurrentUser() {
        List<NotificationItemDto> notifications = new ArrayList<>();

        if (!sessionService.isLoggedIn()) {
            return notifications;
        }

        Long customerId = sessionService.getCurrentProfileId();
        UserSession user = sessionService.getCurrentUser();

        // Customers read their persisted inbox; the derived order/wallet activity below is the fallback
        // for other roles and for history that predates notification-service.
        boolean isCustomer = user != null && !user.isDeliveryAgent() && !user.isMerchant();
        List<NotificationItemDto> stored = isCustomer ? fetchStoredNotifications(customerId) : Collections.emptyList();
        notifications.addAll(stored);
        boolean useStored = !stored.isEmpty();

        // 1. Fetch Orders Activity
        if (!useStored) try {
            ApiResponse<List<OrderDto>> orderResp = (user != null && user.isDeliveryAgent())
                    ? orderClient.getAllOrders(null)
                    : (user != null && user.isMerchant() ? orderClient.getAllOrders(null) : orderClient.getOrdersByCustomer(customerId));

            if (orderResp != null && orderResp.isSuccess() && orderResp.getData() != null) {
                List<OrderDto> orders = orderResp.getData();
                orders.forEach(order -> {
                    String status = order.getOrderStatus() != null ? order.getOrderStatus().toUpperCase() : "CREATED";
                    String icon = switch (status) {
                        case "DELIVERED" -> "✅";
                        case "OUT_FOR_DELIVERY" -> "🚚";
                        case "SHIPPED" -> "✈️";
                        case "PROCESSING" -> "⚙️";
                        case "CANCELLED" -> "❌";
                        case "REFUND_REQUESTED" -> "↩️";
                        case "RETURN_APPROVED", "REFUNDED" -> "💰";
                        case "RETURN_REJECTED" -> "⚠️";
                        default -> "📦";
                    };

                    String statusText = status.replace('_', ' ');
                    String title = "Order #" + order.getOrderId() + " - " + statusText;
                    String msg = "Order #" + order.getOrderId() + " (" + order.getTotalQuantity() + " item(s)) is " + statusText.toLowerCase() + ". Total: ₹" + order.getAmountPaid();
                    boolean isUnread = !"DELIVERED".equals(status);

                    notifications.add(NotificationItemDto.builder()
                            .id("ord_" + order.getOrderId() + "_" + status)
                            .title(title)
                            .message(msg)
                            .type("ORDER")
                            .icon(icon)
                            .timeAgo("Order Update")
                            .link("/orders/" + order.getOrderId())
                            .unread(isUnread)
                            .createdAt(order.getOrderDate() != null ? order.getOrderDate().toString() : LocalDateTime.now().toString())
                            .build());
                });
            }
        } catch (Exception e) {
            log.warn("Failed to fetch order notifications: {}", e.getMessage());
        }

        // 2. Fetch Wallet Activity (Refunds & Topups for customers)
        if (isCustomer && !useStored) {
            try {
                ApiResponse<List<StatementDto>> stmtResp = walletClient.getStatements(customerId);
                if (stmtResp != null && stmtResp.isSuccess() && stmtResp.getData() != null) {
                    List<StatementDto> statements = stmtResp.getData();
                    statements.forEach(stmt -> {
                        String type = stmt.getTransactionType() != null ? stmt.getTransactionType().toUpperCase() : "TRANSACTION";
                        String icon = type.contains("REFUND") ? "🔄" : (type.contains("TOPUP") ? "💰" : "💳");
                        String title = type.contains("REFUND") ? "Refund Credited: ₹" + stmt.getAmount() : "Wallet " + type.replace('_', ' ') + ": ₹" + stmt.getAmount();
                        String msg = (stmt.getTransactionRemarks() != null && !stmt.getTransactionRemarks().isBlank())
                                ? stmt.getTransactionRemarks()
                                : "Amount ₹" + stmt.getAmount() + " processed on " + (stmt.getDateTime() != null ? stmt.getDateTime().toLocalDate() : "recently");

                        notifications.add(NotificationItemDto.builder()
                                .id("stmt_" + stmt.getStatementId())
                                .title(title)
                                .message(msg)
                                .type("WALLET")
                                .icon(icon)
                                .timeAgo("Payment")
                                .link("/wallet/statements")
                                .unread(type.contains("REFUND"))
                                .createdAt(stmt.getDateTime() != null ? stmt.getDateTime().toString() : LocalDateTime.now().toString())
                                .build());
                    });
                }
            } catch (Exception e) {
                log.warn("Failed to fetch wallet notifications: {}", e.getMessage());
            }
        }

        // 3. Platform Promos and Welcome System Notifications
        if (user != null) {
            notifications.add(NotificationItemDto.builder()
                    .id("promo_super_sale")
                    .title("🏷️ Super Summer Sale Live!")
                    .message("Enjoy up to 50% discount on electronics, fashion, and lifestyle products today.")
                    .type("PROMOTION")
                    .icon("🎉")
                    .timeAgo("Promotions")
                    .link("/products")
                    .unread(false)
                    .createdAt(LocalDateTime.now().minusDays(1).toString())
                    .build());

            notifications.add(NotificationItemDto.builder()
                    .id("sec_welcome")
                    .title("🛡️ Welcome to EShoppingZone")
                    .message("Your account is secured with role " + user.getRole() + ". Explore top-rated products and fast checkout.")
                    .type("SECURITY")
                    .icon("🔒")
                    .timeAgo("Security")
                    .link("/profile")
                    .unread(false)
                    .createdAt(LocalDateTime.now().minusDays(3).toString())
                    .build());
        }

        // Sort descending by createdAt
        notifications.sort((a, b) -> {
            if (a.getCreatedAt() == null) return 1;
            if (b.getCreatedAt() == null) return -1;
            return b.getCreatedAt().compareTo(a.getCreatedAt());
        });

        return notifications;
    }

    @PostMapping("/notifications/read-all")
    public String markAllRead() {
        if (!sessionService.isLoggedIn()) {
            return "redirect:/login";
        }
        try {
            notificationClient.markAllRead(sessionService.getCurrentProfileId());
        } catch (Exception e) {
            log.warn("Could not mark notifications as read: {}", e.getMessage());
        }
        return "redirect:/notifications";
    }

    @GetMapping("/api/notifications")
    @ResponseBody
    public ResponseEntity<ApiResponse<List<NotificationItemDto>>> getUserNotifications() {
        List<NotificationItemDto> notifications = fetchAllNotificationsForCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Notifications retrieved successfully", notifications));
    }

    @GetMapping("/notifications")
    public String notificationsPage(
            @RequestParam(required = false, defaultValue = "ALL") String filter,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "6") int size,
            Model model) {
        model.addAttribute("currentUser", sessionService.getCurrentUser());
        model.addAttribute("isLoggedIn", sessionService.isLoggedIn());

        List<NotificationItemDto> allItems = fetchAllNotificationsForCurrentUser();

        // Calculate counts
        long totalCount = allItems.size();
        long orderCount = allItems.stream().filter(n -> "ORDER".equalsIgnoreCase(n.getType())).count();
        long walletCount = allItems.stream().filter(n -> "WALLET".equalsIgnoreCase(n.getType())).count();
        long promoCount = allItems.stream().filter(n -> "PROMOTION".equalsIgnoreCase(n.getType())).count();
        long securityCount = allItems.stream().filter(n -> "SECURITY".equalsIgnoreCase(n.getType())).count();
        long unreadCount = allItems.stream().filter(NotificationItemDto::isUnread).count();

        // Filter list
        List<NotificationItemDto> filtered = allItems.stream()
                .filter(n -> "ALL".equalsIgnoreCase(filter) || filter.equalsIgnoreCase(n.getType()))
                .collect(Collectors.toList());

        PagedResponse<NotificationItemDto> pagedNotifications = PagedResponse.of(filtered, page, size);

        model.addAttribute("pagedNotifications", pagedNotifications);
        model.addAttribute("notifications", pagedNotifications.getContent());
        model.addAttribute("totalCount", totalCount);
        model.addAttribute("orderCount", orderCount);
        model.addAttribute("walletCount", walletCount);
        model.addAttribute("promoCount", promoCount);
        model.addAttribute("securityCount", securityCount);
        model.addAttribute("unreadCount", unreadCount);
        model.addAttribute("selectedFilter", filter.toUpperCase());

        return "notifications";
    }
}
