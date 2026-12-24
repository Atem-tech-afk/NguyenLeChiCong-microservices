package com.example.order_service.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/**
 * DTO yêu cầu tạo mới đơn hàng.
 *
 * @param customerName tên khách hàng
 * @param customerPhone số điện thoại khách hàng
 * @param items danh sách các món đặt trong đơn hàng
 */
public record OrderRequest(
    @NotBlank(message = "Tên khách hàng không được để trống")
    String customerName,

    String customerPhone,

    @NotEmpty(message = "Đơn hàng phải có ít nhất một sản phẩm")
    List<@NotNull @Valid OrderItemRequest> items
) {}
