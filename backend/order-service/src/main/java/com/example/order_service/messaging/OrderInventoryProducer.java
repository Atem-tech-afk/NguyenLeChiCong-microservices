package com.example.order_service.messaging;

import com.example.order_service.config.RabbitMQConfig;
import com.example.order_service.dto.OrderInventoryMessage;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * Producer gửi message yêu cầu trừ tồn kho sang inventory-service qua RabbitMQ.
 */
@Component
public class OrderInventoryProducer {

    private final RabbitTemplate rabbitTemplate;

    /**
     * Khởi tạo {@link OrderInventoryProducer} với {@link RabbitTemplate}.
     *
     * @param rabbitTemplate đối tượng gửi message RabbitMQ
     */
    public OrderInventoryProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * Gửi message trừ tồn kho đơn hàng tới exchange của RabbitMQ.
     *
     * @param message thông tin đơn hàng và danh sách món cần trừ tồn kho
     */
    public void sendInventoryDeductMessage(OrderInventoryMessage message) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.ORDER_INVENTORY_EXCHANGE,
                RabbitMQConfig.ORDER_INVENTORY_ROUTING_KEY,
                message
        );
        System.out.println("OrderInventoryProducer - Đã gửi yêu cầu xử lý tồn kho cho đơn: "
                + message.orderCode() + " (orderId=" + message.orderId() + ")");
    }

    /**
     * Gửi message hoàn lại tồn kho khi hủy đơn hàng tới exchange của RabbitMQ.
     *
     * @param message thông tin đơn hàng và danh sách món cần hoàn tồn kho
     */
    public void sendInventoryRestoreMessage(OrderInventoryMessage message) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.ORDER_INVENTORY_EXCHANGE,
                RabbitMQConfig.ORDER_INVENTORY_RESTORE_ROUTING_KEY,
                message
        );
        System.out.println("OrderInventoryProducer - Đã gửi yêu cầu hoàn tồn kho cho đơn: "
                + message.orderCode() + " (orderId=" + message.orderId() + ")");
    }
}
