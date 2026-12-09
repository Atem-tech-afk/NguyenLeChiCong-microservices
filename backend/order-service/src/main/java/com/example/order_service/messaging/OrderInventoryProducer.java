package com.example.order_service.messaging;

import com.example.order_service.config.RabbitMQConfig;
import com.example.order_service.dto.OrderInventoryMessage;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class OrderInventoryProducer {

    private final RabbitTemplate rabbitTemplate;

    public OrderInventoryProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendInventoryDeductMessage(OrderInventoryMessage message) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.ORDER_INVENTORY_EXCHANGE,
                RabbitMQConfig.ORDER_INVENTORY_ROUTING_KEY,
                message
        );
        System.out.println("OrderInventoryProducer - Đã gửi yêu cầu xử lý tồn kho cho đơn: "
                + message.orderCode() + " (orderId=" + message.orderId() + ")");
    }
}
