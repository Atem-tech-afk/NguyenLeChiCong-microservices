package com.example.menu_service.dto;

import java.math.BigDecimal;

/**
 * DTO trả về thông tin chi tiết món ăn/đồ uống kèm tên danh mục.
 */
public record MenuItemResponse(
    Long id,
    String name,
    BigDecimal price,
    String description,
    String imageUrl,
    Boolean isAvailable,
    Long categoryId,
    String categoryName
) {}
