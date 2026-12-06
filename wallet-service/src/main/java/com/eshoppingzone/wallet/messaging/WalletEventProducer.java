package com.eshoppingzone.wallet.messaging;

import com.eshoppingzone.wallet.dto.event.PaymentFailedEvent;
import com.eshoppingzone.wallet.dto.event.PaymentSuccessfulEvent;
import com.eshoppingzone.wallet.dto.event.WalletTransactionEvent;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WalletEventProducer {

    private static final Logger log = LoggerFactory.getLogger(WalletEventProducer.class);

    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.exchange.eshopping:eshopping.exchange}")
    private String exchange;

    @Value("${rabbitmq.routing-key.payment-success:eshopping.payment.success}")
    private String paymentSuccessRoutingKey;

    @Value("${rabbitmq.routing-key.payment-failed:eshopping.payment.failed}")
    private String paymentFailedRoutingKey;

    @Value("${rabbitmq.routing-key.wallet-topup:eshopping.wallet.topup}")
    private String walletTopupRoutingKey;

    public void publishPaymentSuccessful(PaymentSuccessfulEvent event) {
        try {
            log.info("Publishing PaymentSuccessfulEvent for order ID: {}", event.getOrderId());
            rabbitTemplate.convertAndSend(exchange, paymentSuccessRoutingKey, event);
        } catch (Exception e) {
            log.warn("RabbitMQ unavailable, failed to publish PaymentSuccessfulEvent: {}", e.getMessage());
        }
    }

    public void publishPaymentFailed(PaymentFailedEvent event) {
        try {
            log.info("Publishing PaymentFailedEvent for order ID: {}", event.getOrderId());
            rabbitTemplate.convertAndSend(exchange, paymentFailedRoutingKey, event);
        } catch (Exception e) {
            log.warn("RabbitMQ unavailable, failed to publish PaymentFailedEvent: {}", e.getMessage());
        }
    }

    public void publishWalletTransaction(WalletTransactionEvent event) {
        try {
            log.info("Publishing WalletTransactionEvent for customer ID: {}", event.getCustomerId());
            rabbitTemplate.convertAndSend(exchange, walletTopupRoutingKey, event);
        } catch (Exception e) {
            log.warn("RabbitMQ unavailable, failed to publish WalletTransactionEvent: {}", e.getMessage());
        }
    }
}
