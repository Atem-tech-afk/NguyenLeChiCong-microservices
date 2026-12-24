package com.example.inventory_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Thông điệp cảnh báo nguyên liệu sắp hết hàng gửi định kỳ qua RabbitMQ.
 */
public record LowStockAlertMessage(
        LocalDateTime checkedAt,
        int totalLowStockItems,
        List<LowStockItem> items
) {
    /** Thông tin chi tiết từng nguyên liệu dưới ngưỡng cảnh báo. */
    public record LowStockItem(
            Long ingredientId,
            String name,
            String unit,
            BigDecimal stockQuantity,
            BigDecimal minStockAlert
    ) {
    }
}
