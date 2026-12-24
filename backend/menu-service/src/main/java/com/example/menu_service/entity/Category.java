package com.example.menu_service.entity;

import jakarta.persistence.*;

/**
 * Entity biểu diễn danh mục món ăn/đồ uống (bảng categories).
 */
@Entity
@Table(name = "categories")
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 255)
    private String description;

    /** Khởi tạo danh mục mặc định. */
    public Category() {
    }

    /** Khởi tạo danh mục với ID, tên và mô tả. */
    public Category(Long id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }

    /** Lấy ID danh mục. */
    public Long getId() {
        return id;
    }

    /** Gán ID danh mục. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Lấy tên danh mục. */
    public String getName() {
        return name;
    }

    /** Gán tên danh mục. */
    public void setName(String name) {
        this.name = name;
    }

    /** Lấy mô tả danh mục. */
    public String getDescription() {
        return description;
    }

    /** Gán mô tả danh mục. */
    public void setDescription(String description) {
        this.description = description;
    }
}
