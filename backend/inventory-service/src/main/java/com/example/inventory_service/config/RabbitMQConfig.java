package com.example.inventory_service.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Cấu hình Exchange, Queue, Binding và bộ chuyển đổi JSON cho RabbitMQ trong inventory-service.
 */
@Configuration
public class RabbitMQConfig {

    public static final String ORDER_INVENTORY_EXCHANGE = "order.inventory.exchange";
    public static final String ORDER_INVENTORY_QUEUE = "order.inventory.queue";
    public static final String ORDER_INVENTORY_ROUTING_KEY = "order.inventory.deduct";
    public static final String ORDER_INVENTORY_RESTORE_QUEUE = "order.inventory.restore.queue";
    public static final String ORDER_INVENTORY_RESTORE_ROUTING_KEY = "order.inventory.restore";
    public static final String LOW_STOCK_ALERT_QUEUE = "inventory.lowstock.queue";
    public static final String LOW_STOCK_ALERT_ROUTING_KEY = "inventory.lowstock";

    /** Khởi tạo DirectExchange xử lý trừ/hoàn kho từ đơn hàng. */
    @Bean
    public DirectExchange orderInventoryExchange() {
        return new DirectExchange(ORDER_INVENTORY_EXCHANGE, true, false);
    }

    /** Khởi tạo Queue bền vững nhận sự kiện trừ kho. */
    @Bean
    public Queue orderInventoryQueue() {
        return new Queue(ORDER_INVENTORY_QUEUE, true);
    }

    /** Khởi tạo Queue bền vững nhận sự kiện hoàn tồn kho khi hủy đơn. */
    @Bean
    public Queue orderInventoryRestoreQueue() {
        return new Queue(ORDER_INVENTORY_RESTORE_QUEUE, true);
    }

    /** Gắn kết Queue với Exchange theo routing key trừ kho. */
    @Bean
    public Binding orderInventoryBinding(Queue orderInventoryQueue, DirectExchange orderInventoryExchange) {
        return BindingBuilder.bind(orderInventoryQueue)
                .to(orderInventoryExchange)
                .with(ORDER_INVENTORY_ROUTING_KEY);
    }

    /** Gắn kết Queue hoàn tồn kho với Exchange theo routing key restore. */
    @Bean
    public Binding orderInventoryRestoreBinding(Queue orderInventoryRestoreQueue, DirectExchange orderInventoryExchange) {
        return BindingBuilder.bind(orderInventoryRestoreQueue)
                .to(orderInventoryExchange)
                .with(ORDER_INVENTORY_RESTORE_ROUTING_KEY);
    }

    /** Khởi tạo Queue bền vững nhận cảnh báo nguyên liệu sắp hết hàng từ Scheduler. */
    @Bean
    public Queue lowStockAlertQueue() {
        return new Queue(LOW_STOCK_ALERT_QUEUE, true);
    }

    /** Gắn kết Queue cảnh báo tồn kho thấp với Exchange theo routing key tương ứng. */
    @Bean
    public Binding lowStockAlertBinding(Queue lowStockAlertQueue, DirectExchange orderInventoryExchange) {
        return BindingBuilder.bind(lowStockAlertQueue)
                .to(orderInventoryExchange)
                .with(LOW_STOCK_ALERT_ROUTING_KEY);
    }

    /** Cấu hình converter chuyển đổi message sang định dạng JSON. */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
