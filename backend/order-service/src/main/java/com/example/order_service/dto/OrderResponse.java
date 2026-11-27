package com.example.order_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
    Long id,
    String orderCode,
    String customerName,
    String customerPhone,
    LocalDateTime orderDate,
    String status,
    BigDecimal totalAmount,
    List<OrderItemResponse> items
) {}
