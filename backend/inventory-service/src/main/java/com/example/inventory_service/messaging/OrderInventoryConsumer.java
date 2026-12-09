package com.example.inventory_service.messaging;

import com.example.inventory_service.config.RabbitMQConfig;
import com.example.inventory_service.dto.OrderInventoryMessage;
import com.example.inventory_service.entity.InventoryTransaction;
import com.example.inventory_service.service.InventoryService;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrderInventoryConsumer {

    private final InventoryService inventoryService;

    public OrderInventoryConsumer(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @RabbitListener(queues = RabbitMQConfig.ORDER_INVENTORY_QUEUE)
    public void handleOrderInventoryDeduct(OrderInventoryMessage message) {
        System.out.println("OrderInventoryConsumer - Nhận yêu cầu xử lý tồn kho: " + message);
        try {
            List<InventoryTransaction> transactions = inventoryService.processOrderInventory(message);
            System.out.println("OrderInventoryConsumer - Đã cập nhật tồn kho thành công ("
                    + transactions.size() + " giao dịch) cho orderId=" + message.orderId());
        } catch (IllegalArgumentException | IllegalStateException ex) {
            System.err.println("OrderInventoryConsumer - Dữ liệu không hợp lệ hoặc không đủ tồn kho: " + ex.getMessage());
            throw new AmqpRejectAndDontRequeueException(ex.getMessage(), ex);
        }
    }
}
