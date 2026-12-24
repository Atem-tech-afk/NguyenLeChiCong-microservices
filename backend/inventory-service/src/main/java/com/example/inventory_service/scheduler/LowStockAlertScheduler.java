package com.example.inventory_service.scheduler;

import com.example.inventory_service.config.RabbitMQConfig;
import com.example.inventory_service.dto.LowStockAlertMessage;
import com.example.inventory_service.entity.Ingredient;
import com.example.inventory_service.service.InventoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Tác vụ định kỳ (@Scheduled) quét nguyên liệu sắp hết hàng và gửi cảnh báo qua RabbitMQ.
 */
@Component
public class LowStockAlertScheduler {

    private static final Logger log = LoggerFactory.getLogger(LowStockAlertScheduler.class);

    private final InventoryService inventoryService;
    private final RabbitTemplate rabbitTemplate;

    public LowStockAlertScheduler(InventoryService inventoryService, RabbitTemplate rabbitTemplate) {
        this.inventoryService = inventoryService;
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * Quét danh sách nguyên liệu tồn kho thấp theo chu kỳ cấu hình (mặc định 60 giây)
     * và đẩy thông báo cảnh báo lên RabbitMQ nếu phát hiện nguyên liệu cần nhập thêm.
     */
    @Scheduled(fixedRateString = "${app.scheduler.low-stock-rate-ms:60000}")
    public void checkAndPublishLowStockAlert() {
        List<Ingredient> lowStockList = inventoryService.getLowStockIngredients();
        if (lowStockList.isEmpty()) {
            log.debug("[Scheduler] Kiểm tra tồn kho định kỳ: tất cả nguyên liệu đều đủ ngưỡng an toàn.");
            return;
        }

        List<LowStockAlertMessage.LowStockItem> items = lowStockList.stream()
                .map(ing -> new LowStockAlertMessage.LowStockItem(
                        ing.getId(),
                        ing.getName(),
                        ing.getUnit(),
                        ing.getStockQuantity(),
                        ing.getMinStockAlert()
                ))
                .toList();

        LowStockAlertMessage alert = new LowStockAlertMessage(
                LocalDateTime.now(),
                items.size(),
                items
        );

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.ORDER_INVENTORY_EXCHANGE,
                RabbitMQConfig.LOW_STOCK_ALERT_ROUTING_KEY,
                alert
        );
        log.warn("[Scheduler] Đã gửi cảnh báo {} nguyên liệu sắp hết hàng qua RabbitMQ.", items.size());
    }
}
