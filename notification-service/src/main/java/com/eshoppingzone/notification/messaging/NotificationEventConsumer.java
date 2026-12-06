package com.eshoppingzone.notification.messaging;

import com.eshoppingzone.notification.dto.NotificationRequest;
import com.eshoppingzone.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

/**
 * Turns domain events published by order-service and wallet-service into stored notifications.
 * Payloads are read as generic maps so this service does not depend on the producers' classes.
 */
@Component
@RequiredArgsConstructor
public class NotificationEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(NotificationEventConsumer.class);

    private final NotificationService notificationService;

    @RabbitListener(queues = "${rabbitmq.queue.notifications:eshopping.notification.queue}")
    public void handleEvent(Map<String, Object> event, @Header(AmqpHeaders.RECEIVED_ROUTING_KEY) String routingKey) {
        try {
            Optional<NotificationRequest> request = NotificationFactory.fromEvent(routingKey, event);
            if (request.isEmpty()) {
                log.debug("Ignoring event with routing key {}", routingKey);
                return;
            }
            notificationService.create(request.get());
            log.info("Stored notification for user {} from event {}", request.get().getUserId(), routingKey);
        } catch (Exception e) {
            // Never let a malformed event poison the queue; log and drop it.
            log.error("Failed to process event {}: {}", routingKey, e.getMessage());
        }
    }
}
