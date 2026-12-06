package com.eshoppingzone.notification.messaging;

import com.eshoppingzone.notification.dto.NotificationRequest;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/** Maps a routing key and event payload to the notification a customer should see. */
final class NotificationFactory {

    private NotificationFactory() {
    }

    static Optional<NotificationRequest> fromEvent(String routingKey, Map<String, Object> event) {
        if (routingKey == null || event == null) {
            return Optional.empty();
        }
        Long customerId = asLong(event.get("customerId"));
        if (customerId == null) {
            return Optional.empty();
        }
        Long orderId = asLong(event.get("orderId"));
        String orderLink = orderId != null ? "/orders/" + orderId : "/orders";

        return switch (routingKey) {
            case "eshopping.order.created" -> Optional.of(build(customerId, "ORDER",
                    "Order #" + orderId + " placed",
                    "Your order #" + orderId + " for ₹" + event.get("amount") + " has been placed successfully.",
                    orderId, orderLink));
            case "eshopping.order.status.changed" -> {
                String status = pretty(event.get("newStatus"));
                yield Optional.of(build(customerId, "ORDER",
                        "Order #" + orderId + " - " + status,
                        "Your order #" + orderId + " is now " + status.toLowerCase(Locale.ROOT) + ".",
                        orderId, orderLink));
            }
            case "eshopping.order.cancelled" -> Optional.of(build(customerId, "ORDER",
                    "Order #" + orderId + " cancelled",
                    "Your order #" + orderId + " was cancelled."
                            + (event.get("refundAmount") != null ? " A refund of ₹" + event.get("refundAmount") + " is on its way." : ""),
                    orderId, orderLink));
            case "eshopping.payment.success" -> Optional.of(build(customerId, "PAYMENT",
                    "Payment received",
                    "We received your payment of ₹" + event.get("amountPaid") + " for order #" + orderId + ".",
                    orderId, orderLink));
            case "eshopping.payment.failed" -> Optional.of(build(customerId, "PAYMENT",
                    "Payment failed",
                    "Payment for order #" + orderId + " failed"
                            + (event.get("reason") != null ? ": " + event.get("reason") : "") + ".",
                    orderId, orderLink));
            case "eshopping.wallet.topup" -> Optional.of(build(customerId, "WALLET",
                    "Wallet credited",
                    "₹" + event.get("amount") + " was added to your wallet. New balance: ₹" + event.get("balanceAfter") + ".",
                    null, "/wallet/statements"));
            default -> Optional.empty();
        };
    }

    private static NotificationRequest build(Long userId, String type, String title, String message,
                                             Long referenceId, String link) {
        return NotificationRequest.builder()
                .userId(userId).type(type).title(title).message(message)
                .referenceId(referenceId).link(link)
                .build();
    }

    private static String pretty(Object status) {
        return status == null ? "UPDATED" : status.toString().replace('_', ' ');
    }

    private static Long asLong(Object value) {
        if (value instanceof Number n) {
            return n.longValue();
        }
        if (value instanceof String s && !s.isBlank()) {
            try {
                return Long.parseLong(s.trim());
            } catch (NumberFormatException ignored) {
                return null;
            }
        }
        return null;
    }
}
