package com.example.order_service.dto;

import java.math.BigDecimal;

public record OrderItemResponse(
    Long id,
    Long menuItemId,
    String itemName,
    Integer quantity,
    BigDecimal unitPrice,
    BigDecimal subtotal
) {}
