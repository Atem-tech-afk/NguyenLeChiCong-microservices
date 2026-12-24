package com.example.order_service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO phản hồi thông tin đơn hàng.
 *
 * @param id mã định danh đơn hàng
 * @param orderCode mã đơn hàng
 * @param customerName tên khách hàng
 * @param customerPhone số điện thoại khách hàng
 * @param orderDate thời điểm tạo đơn
 * @param status trạng thái đơn hàng
 * @param totalAmount tổng giá trị đơn hàng
 * @param items danh sách chi tiết các món trong đơn
 */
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
