package com.example.inventory_service.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * DTO nhận dữ liệu tạo mới hoặc cập nhật nguyên liệu.
 */
public record IngredientRequest(
        @NotBlank(message = "Tên nguyên liệu không được để trống")
        @Size(max = 150, message = "Tên nguyên liệu tối đa 150 ký tự")
        String name,

        @NotBlank(message = "Đơn vị tính không được để trống")
        @Size(max = 30, message = "Đơn vị tính tối đa 30 ký tự")
        String unit,

        @DecimalMin(value = "0.0", message = "Số lượng tồn kho không được âm")
        BigDecimal stockQuantity,

        @DecimalMin(value = "0.0", message = "Mức cảnh báo tồn kho không được âm")
        BigDecimal minStockAlert,

        @DecimalMin(value = "0.0", message = "Giá vốn không được âm")
        BigDecimal costPrice
) {}
