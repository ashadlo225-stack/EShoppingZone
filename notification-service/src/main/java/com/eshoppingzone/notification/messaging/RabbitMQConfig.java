package com.eshoppingzone.notification.messaging;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Notification service owns its own queue so it receives a copy of every order, payment and wallet
 * event without competing with the consumers in order-service and wallet-service.
 */
@Configuration
public class RabbitMQConfig {

    @Value("${rabbitmq.exchange.eshopping:eshopping.exchange}")
    private String exchange;

    @Value("${rabbitmq.queue.notifications:eshopping.notification.queue}")
    private String notificationQueue;

    @Bean
    public TopicExchange eshoppingExchange() {
        return new TopicExchange(exchange);
    }

    @Bean
    public Queue notificationQueue() {
        return QueueBuilder.durable(notificationQueue).build();
    }

    @Bean
    public Binding orderEventsBinding() {
        return BindingBuilder.bind(notificationQueue()).to(eshoppingExchange()).with("eshopping.order.#");
    }

    @Bean
    public Binding paymentEventsBinding() {
        return BindingBuilder.bind(notificationQueue()).to(eshoppingExchange()).with("eshopping.payment.#");
    }

    @Bean
    public Binding walletEventsBinding() {
        return BindingBuilder.bind(notificationQueue()).to(eshoppingExchange()).with("eshopping.wallet.#");
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
