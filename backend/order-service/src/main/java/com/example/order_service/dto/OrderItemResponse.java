package com.example.order_service.dto;

import java.math.BigDecimal;

/**
 * DTO phản hồi thông tin chi tiết một dòng sản phẩm trong đơn hàng.
 *
 * @param id mã định danh dòng đơn hàng
 * @param menuItemId mã món trong thực đơn
 * @param itemName tên món
 * @param quantity số lượng
 * @param unitPrice đơn giá
 * @param subtotal thành tiền
 */
public record OrderItemResponse(
    Long id,
    Long menuItemId,
    String itemName,
    Integer quantity,
    BigDecimal unitPrice,
    BigDecimal subtotal
) {}
