package com.eshoppingzone.order.messaging;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Value("${rabbitmq.exchange.eshopping:eshopping.exchange}")
    private String exchange;

    @Value("${rabbitmq.queue.order-events:eshopping.order.events.queue}")
    private String orderEventsQueue;

    @Value("${rabbitmq.queue.order-payment-notifications:eshopping.order.payment.notifications.queue}")
    private String paymentNotificationsQueue;

    @Value("${rabbitmq.routing-key.order-created:eshopping.order.created}")
    private String orderCreatedRoutingKey;

    @Value("${rabbitmq.routing-key.order-status-changed:eshopping.order.status.changed}")
    private String orderStatusChangedRoutingKey;

    @Value("${rabbitmq.routing-key.order-cancelled:eshopping.order.cancelled}")
    private String orderCancelledRoutingKey;

    @Value("${rabbitmq.routing-key.payment-success:eshopping.payment.success}")
    private String paymentSuccessRoutingKey;

    @Bean
    public TopicExchange eshoppingExchange() {
        return new TopicExchange(exchange);
    }

    @Bean
    public Queue orderEventsQueue() {
        return QueueBuilder.durable(orderEventsQueue).build();
    }

    @Bean
    public Queue paymentNotificationsQueue() {
        return QueueBuilder.durable(paymentNotificationsQueue).build();
    }

    @Bean
    public Binding orderCreatedBinding() {
        return BindingBuilder.bind(orderEventsQueue())
                .to(eshoppingExchange())
                .with(orderCreatedRoutingKey);
    }

    @Bean
    public Binding orderStatusChangedBinding() {
        return BindingBuilder.bind(orderEventsQueue())
                .to(eshoppingExchange())
                .with(orderStatusChangedRoutingKey);
    }

    @Bean
    public Binding orderCancelledBinding() {
        return BindingBuilder.bind(orderEventsQueue())
                .to(eshoppingExchange())
                .with(orderCancelledRoutingKey);
    }

    @Bean
    public Binding paymentNotificationBinding() {
        return BindingBuilder.bind(paymentNotificationsQueue())
                .to(eshoppingExchange())
                .with(paymentSuccessRoutingKey);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter());
        return template;
    }
}
