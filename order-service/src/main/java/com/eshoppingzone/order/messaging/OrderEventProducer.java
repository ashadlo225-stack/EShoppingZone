package com.eshoppingzone.order.messaging;

import com.eshoppingzone.order.dto.event.OrderCancelledEvent;
import com.eshoppingzone.order.dto.event.OrderCreatedEvent;
import com.eshoppingzone.order.dto.event.OrderStatusChangedEvent;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderEventProducer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventProducer.class);

    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.exchange.eshopping:eshopping.exchange}")
    private String exchange;

    @Value("${rabbitmq.routing-key.order-created:eshopping.order.created}")
    private String orderCreatedRoutingKey;

    @Value("${rabbitmq.routing-key.order-status-changed:eshopping.order.status.changed}")
    private String orderStatusChangedRoutingKey;

    @Value("${rabbitmq.routing-key.order-cancelled:eshopping.order.cancelled}")
    private String orderCancelledRoutingKey;

    public void publishOrderCreated(OrderCreatedEvent event) {
        try {
            log.info("Publishing OrderCreatedEvent for order ID: {}", event.getOrderId());
            rabbitTemplate.convertAndSend(exchange, orderCreatedRoutingKey, event);
        } catch (Exception e) {
            log.warn("RabbitMQ unavailable, failed to publish OrderCreatedEvent: {}", e.getMessage());
        }
    }

    public void publishOrderStatusChanged(OrderStatusChangedEvent event) {
        try {
            log.info("Publishing OrderStatusChangedEvent for order ID: {}", event.getOrderId());
            rabbitTemplate.convertAndSend(exchange, orderStatusChangedRoutingKey, event);
        } catch (Exception e) {
            log.warn("RabbitMQ unavailable, failed to publish OrderStatusChangedEvent: {}", e.getMessage());
        }
    }

    public void publishOrderCancelled(OrderCancelledEvent event) {
        try {
            log.info("Publishing OrderCancelledEvent for order ID: {}", event.getOrderId());
            rabbitTemplate.convertAndSend(exchange, orderCancelledRoutingKey, event);
        } catch (Exception e) {
            log.warn("RabbitMQ unavailable, failed to publish OrderCancelledEvent: {}", e.getMessage());
        }
    }
}
