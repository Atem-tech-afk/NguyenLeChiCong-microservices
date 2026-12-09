package com.example.order_service.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String QUEUE_NAME = "email.queue";

    public static final String ORDER_INVENTORY_EXCHANGE = "order.inventory.exchange";
    public static final String ORDER_INVENTORY_QUEUE = "order.inventory.queue";
    public static final String ORDER_INVENTORY_ROUTING_KEY = "order.inventory.deduct";

    @Bean
    public Queue emailQueue() {
        return new Queue(QUEUE_NAME, true);
    }

    @Bean
    public DirectExchange orderInventoryExchange() {
        return new DirectExchange(ORDER_INVENTORY_EXCHANGE, true, false);
    }

    @Bean
    public Queue orderInventoryQueue() {
        return new Queue(ORDER_INVENTORY_QUEUE, true);
    }

    @Bean
    public Binding orderInventoryBinding(Queue orderInventoryQueue, DirectExchange orderInventoryExchange) {
        return BindingBuilder.bind(orderInventoryQueue)
                .to(orderInventoryExchange)
                .with(ORDER_INVENTORY_ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
