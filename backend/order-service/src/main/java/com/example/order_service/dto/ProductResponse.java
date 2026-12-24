package com.example.order_service.dto;

import java.math.BigDecimal;

/**
 * DTO chứa thông tin sản phẩm nhận từ product-service.
 *
 * @param id mã định danh sản phẩm
 * @param name tên sản phẩm
 * @param price đơn giá sản phẩm
 */
public record ProductResponse(
    Long id,
    String name,
    BigDecimal price
) {}
