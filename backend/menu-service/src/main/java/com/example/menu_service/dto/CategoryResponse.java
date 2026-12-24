package com.example.menu_service.dto;

/**
 * DTO trả về thông tin danh mục món ăn/đồ uống.
 */
public record CategoryResponse(
    Long id,
    String name,
    String description
) {}
