package com.eshoppingzone.wallet.messaging;

import com.eshoppingzone.wallet.dto.event.OrderCreatedEvent;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WalletEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(WalletEventConsumer.class);

    @RabbitListener(queues = "${rabbitmq.queue.order-events:eshopping.order.events.queue}")
    public void handleOrderCreatedEvent(OrderCreatedEvent event) {
        log.info("Received OrderCreatedEvent via RabbitMQ in Wallet Service for order ID: {}, customer ID: {}, amount: {}",
                event.getOrderId(), event.getCustomerId(), event.getAmount());
    }
}
