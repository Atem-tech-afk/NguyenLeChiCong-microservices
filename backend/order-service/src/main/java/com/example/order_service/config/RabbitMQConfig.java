package com.example.order_service.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Cấu hình RabbitMQ gồm exchange, queue, binding và bộ chuyển đổi JSON cho order-service.
 */
@Configuration
public class RabbitMQConfig {

    public static final String QUEUE_NAME = "email.queue";

    public static final String ORDER_INVENTORY_EXCHANGE = "order.inventory.exchange";
    public static final String ORDER_INVENTORY_QUEUE = "order.inventory.queue";
    public static final String ORDER_INVENTORY_ROUTING_KEY = "order.inventory.deduct";
    public static final String ORDER_INVENTORY_RESTORE_QUEUE = "order.inventory.restore.queue";
    public static final String ORDER_INVENTORY_RESTORE_ROUTING_KEY = "order.inventory.restore";

    /**
     * Khai báo hàng đợi gửi email.
     *
     * @return đối tượng {@link Queue} bền vững cho email
     */
    @Bean
    public Queue emailQueue() {
        return new Queue(QUEUE_NAME, true);
    }

    /**
     * Khai báo Direct Exchange dùng cho luồng trừ tồn kho đơn hàng.
     *
     * @return đối tượng {@link DirectExchange}
     */
    @Bean
    public DirectExchange orderInventoryExchange() {
        return new DirectExchange(ORDER_INVENTORY_EXCHANGE, true, false);
    }

    /**
     * Khai báo hàng đợi xử lý tồn kho đơn hàng.
     *
     * @return đối tượng {@link Queue} bền vững cho tồn kho
     */
    @Bean
    public Queue orderInventoryQueue() {
        return new Queue(ORDER_INVENTORY_QUEUE, true);
    }

    /**
     * Liên kết hàng đợi tồn kho với exchange theo routing key tương ứng.
     *
     * @param orderInventoryQueue hàng đợi tồn kho
     * @param orderInventoryExchange exchange tồn kho
     * @return đối tượng {@link Binding}
     */
    @Bean
    public Binding orderInventoryBinding(Queue orderInventoryQueue, DirectExchange orderInventoryExchange) {
        return BindingBuilder.bind(orderInventoryQueue)
                .to(orderInventoryExchange)
                .with(ORDER_INVENTORY_ROUTING_KEY);
    }

    /**
     * Khai báo hàng đợi hoàn tồn kho khi hủy đơn hàng.
     *
     * @return đối tượng {@link Queue} bền vững cho hoàn tồn kho
     */
    @Bean
    public Queue orderInventoryRestoreQueue() {
        return new Queue(ORDER_INVENTORY_RESTORE_QUEUE, true);
    }

    /**
     * Liên kết hàng đợi hoàn tồn kho với exchange theo routing key restore.
     *
     * @param orderInventoryRestoreQueue hàng đợi hoàn tồn kho
     * @param orderInventoryExchange exchange tồn kho
     * @return đối tượng {@link Binding}
     */
    @Bean
    public Binding orderInventoryRestoreBinding(Queue orderInventoryRestoreQueue, DirectExchange orderInventoryExchange) {
        return BindingBuilder.bind(orderInventoryRestoreQueue)
                .to(orderInventoryExchange)
                .with(ORDER_INVENTORY_RESTORE_ROUTING_KEY);
    }

    /**
     * Cấu hình bộ chuyển đổi message dạng JSON bằng Jackson.
     *
     * @return đối tượng {@link MessageConverter}
     */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
