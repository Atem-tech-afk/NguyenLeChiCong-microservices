package com.example.inventory_service.dto;

import java.util.List;

/**
 * DTO chứa thông điệp sự kiện trừ/cập nhật tồn kho từ đơn hàng qua RabbitMQ.
 */
public record OrderInventoryMessage(
        Long orderId,
        String orderCode,
        List<OrderInventoryItem> items
) {
    /**
     * Chi tiết từng nguyên liệu hoặc món cần xử lý tồn kho trong đơn hàng.
     */
    public record OrderInventoryItem(
            Long ingredientId,
            Long menuItemId,
            String itemName,
            Integer quantity
    ) {
    }
}
