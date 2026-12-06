package com.eshoppingzone.notification.messaging;

import com.eshoppingzone.notification.dto.NotificationRequest;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class NotificationFactoryTest {

    @Test
    void orderCreatedBecomesOrderNotification() {
        Optional<NotificationRequest> result = NotificationFactory.fromEvent("eshopping.order.created",
                Map.of("orderId", 12, "customerId", 3, "amount", 499));

        assertTrue(result.isPresent());
        assertEquals(3L, result.get().getUserId());
        assertEquals("ORDER", result.get().getType());
        assertEquals(12L, result.get().getReferenceId());
        assertEquals("/orders/12", result.get().getLink());
    }

    @Test
    void statusChangeUsesReadableStatus() {
        Optional<NotificationRequest> result = NotificationFactory.fromEvent("eshopping.order.status.changed",
                Map.of("orderId", 7, "customerId", 3, "newStatus", "OUT_FOR_DELIVERY"));

        assertTrue(result.isPresent());
        assertEquals("Order #7 - OUT FOR DELIVERY", result.get().getTitle());
    }

    @Test
    void walletTopupLinksToStatements() {
        Optional<NotificationRequest> result = NotificationFactory.fromEvent("eshopping.wallet.topup",
                Map.of("customerId", "9", "amount", 100, "balanceAfter", 350));

        assertTrue(result.isPresent());
        assertEquals("WALLET", result.get().getType());
        assertEquals("/wallet/statements", result.get().getLink());
    }

    @Test
    void unknownRoutingKeyIsIgnored() {
        assertTrue(NotificationFactory.fromEvent("eshopping.something.else", Map.of("customerId", 1)).isEmpty());
    }

    @Test
    void eventWithoutCustomerIsIgnored() {
        assertTrue(NotificationFactory.fromEvent("eshopping.order.created", Map.of("orderId", 1)).isEmpty());
    }
}
