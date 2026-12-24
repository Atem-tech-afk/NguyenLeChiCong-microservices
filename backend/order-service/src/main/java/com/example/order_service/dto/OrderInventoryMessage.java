package com.example.order_service.dto;

import java.util.List;

/**
 * DTO message gửi sang inventory-service qua RabbitMQ để xử lý trừ tồn kho cho đơn hàng.
 *
 * @param orderId mã định danh đơn hàng
 * @param orderCode mã đơn hàng
 * @param items danh sách món cần trừ tồn kho
 */
public record OrderInventoryMessage(
        Long orderId,
        String orderCode,
        List<OrderInventoryItem> items
) {
    /**
     * Chi tiết từng món trong message trừ tồn kho.
     *
     * @param ingredientId mã nguyên liệu (nếu có)
     * @param menuItemId mã món trong thực đơn
     * @param itemName tên món
     * @param quantity số lượng đặt
     */
    public record OrderInventoryItem(
            Long ingredientId,
            Long menuItemId,
            String itemName,
            Integer quantity
    ) {
    }
}
