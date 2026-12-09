package com.example.inventory_service.dto;

import java.util.List;

public record OrderInventoryMessage(
        Long orderId,
        String orderCode,
        List<OrderInventoryItem> items
) {
    public record OrderInventoryItem(
            Long ingredientId,
            Long menuItemId,
            String itemName,
            Integer quantity
    ) {
    }
}
