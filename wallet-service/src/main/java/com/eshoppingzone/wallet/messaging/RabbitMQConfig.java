package com.eshoppingzone.wallet.messaging;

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

    @Value("${rabbitmq.queue.wallet-payment:eshopping.wallet.payment.queue}")
    private String walletPaymentQueue;

    @Value("${rabbitmq.routing-key.payment-success:eshopping.payment.success}")
    private String paymentSuccessRoutingKey;

    @Value("${rabbitmq.routing-key.wallet-topup:eshopping.wallet.topup}")
    private String walletTopupRoutingKey;

    @Bean
    public TopicExchange eshoppingExchange() {
        return new TopicExchange(exchange);
    }

    @Bean
    public Queue walletPaymentQueue() {
        return QueueBuilder.durable(walletPaymentQueue).build();
    }

    @Bean
    public Binding paymentSuccessBinding() {
        return BindingBuilder.bind(walletPaymentQueue())
                .to(eshoppingExchange())
                .with(paymentSuccessRoutingKey);
    }

    @Bean
    public Binding walletTopupBinding() {
        return BindingBuilder.bind(walletPaymentQueue())
                .to(eshoppingExchange())
                .with(walletTopupRoutingKey);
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
