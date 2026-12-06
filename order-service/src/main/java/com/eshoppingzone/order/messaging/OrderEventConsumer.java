package com.eshoppingzone.order.messaging;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class OrderEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderEventConsumer.class);

    @RabbitListener(queues = "${rabbitmq.queue.order-payment-notifications:eshopping.order.payment.notifications.queue}")
    public void handlePaymentSuccessNotification(Map<String, Object> message) {
        log.info("Received Payment Notification via RabbitMQ in Order Service: {}", message);
    }
}
