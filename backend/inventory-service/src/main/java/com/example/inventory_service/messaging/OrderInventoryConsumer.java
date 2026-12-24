package com.example.inventory_service.messaging;

import com.example.inventory_service.config.RabbitMQConfig;
import com.example.inventory_service.dto.LowStockAlertMessage;
import com.example.inventory_service.dto.OrderInventoryMessage;
import com.example.inventory_service.entity.InventoryTransaction;
import com.example.inventory_service.service.InventoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Consumer lắng nghe message từ RabbitMQ để xử lý trừ/hoàn tồn kho theo đơn hàng.
 */
@Component
public class OrderInventoryConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderInventoryConsumer.class);

    private final InventoryService inventoryService;

    public OrderInventoryConsumer(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    /** Nhận và xử lý message trừ/hoàn tồn kho từ hàng đợi RabbitMQ. */
    @RabbitListener(queues = RabbitMQConfig.ORDER_INVENTORY_QUEUE)
    public void handleOrderInventoryDeduct(OrderInventoryMessage message) {
        log.info("Nhận yêu cầu xử lý tồn kho: orderId={}, orderCode={}",
                message != null ? message.orderId() : null,
                message != null ? message.orderCode() : null);
        try {
            List<InventoryTransaction> transactions = inventoryService.processOrderInventory(message);
            log.info("Đã cập nhật tồn kho thành công ({} giao dịch) cho orderId={}",
                    transactions.size(), message.orderId());
        } catch (IllegalArgumentException | IllegalStateException ex) {
            log.error("Dữ liệu không hợp lệ hoặc không đủ tồn kho cho orderId={}: {}",
                    message != null ? message.orderId() : null, ex.getMessage());
            throw new AmqpRejectAndDontRequeueException(ex.getMessage(), ex);
        }
    }

    /** Nhận và xử lý message hoàn tồn kho khi đơn hàng bị hủy từ hàng đợi RabbitMQ. */
    @RabbitListener(queues = RabbitMQConfig.ORDER_INVENTORY_RESTORE_QUEUE)
    public void handleOrderInventoryRestore(OrderInventoryMessage message) {
        log.info("Nhận yêu cầu hoàn tồn kho: orderId={}, orderCode={}",
                message != null ? message.orderId() : null,
                message != null ? message.orderCode() : null);
        try {
            List<InventoryTransaction> transactions = inventoryService.restoreOrderInventory(message);
            log.info("Đã hoàn tồn kho thành công ({} giao dịch) cho orderId={}",
                    transactions.size(), message.orderId());
        } catch (IllegalArgumentException | IllegalStateException ex) {
            log.error("Dữ liệu hoàn tồn kho không hợp lệ cho orderId={}: {}",
                    message != null ? message.orderId() : null, ex.getMessage());
            throw new AmqpRejectAndDontRequeueException(ex.getMessage(), ex);
        }
    }

    /** Nhận và ghi nhận cảnh báo nguyên liệu sắp hết hàng từ Scheduler qua RabbitMQ. */
    @RabbitListener(queues = RabbitMQConfig.LOW_STOCK_ALERT_QUEUE)
    public void handleLowStockAlert(LowStockAlertMessage alert) {
        if (alert == null || alert.items() == null || alert.items().isEmpty()) {
            return;
        }
        log.warn("[RabbitMQ Alert] Có {} nguyên liệu sắp hết hàng (lúc {}): {}",
                alert.totalLowStockItems(),
                alert.checkedAt(),
                alert.items().stream().map(i -> i.name() + " (" + i.stockQuantity() + "/" + i.minStockAlert() + " " + i.unit() + ")").toList());
    }
}
