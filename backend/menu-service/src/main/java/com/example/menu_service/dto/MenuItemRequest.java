package com.example.menu_service.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * DTO nhận dữ liệu tạo mới hoặc cập nhật món trong thực đơn.
 */
public record MenuItemRequest(
    @NotBlank(message = "Tên món không được để trống")
    @Size(max = 150, message = "Tên món tối đa 150 ký tự")
    String name,

    @NotNull(message = "Giá không được để trống")
    @Positive(message = "Giá phải lớn hơn 0")
    BigDecimal price,

    @Size(max = 500, message = "Mô tả tối đa 500 ký tự")
    String description,

    String imageUrl,

    Boolean isAvailable,

    @NotNull(message = "Danh mục không được để trống")
    Long categoryId
) {}
