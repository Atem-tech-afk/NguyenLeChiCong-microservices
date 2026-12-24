package com.example.menu_service.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * Entity biểu diễn món ăn hoặc đồ uống trong thực đơn (bảng menu_items).
 */
@Entity
@Table(name = "menu_items")
public class MenuItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(length = 500)
    private String description;

    private String imageUrl;

    private Boolean isAvailable = true;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "category_id")
    private Category category;

    /** Khởi tạo món mặc định. */
    public MenuItem() {
    }

    /** Khởi tạo món với đầy đủ thông tin giá, mô tả, hình ảnh, trạng thái và danh mục. */
    public MenuItem(Long id, String name, BigDecimal price, String description, String imageUrl, Boolean isAvailable, Category category) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.description = description;
        this.imageUrl = imageUrl;
        this.isAvailable = isAvailable;
        this.category = category;
    }

    /** Lấy ID món. */
    public Long getId() {
        return id;
    }

    /** Gán ID món. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Lấy tên món. */
    public String getName() {
        return name;
    }

    /** Gán tên món. */
    public void setName(String name) {
        this.name = name;
    }

    /** Lấy giá bán của món. */
    public BigDecimal getPrice() {
        return price;
    }

    /** Gán giá bán của món. */
    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    /** Lấy mô tả món. */
    public String getDescription() {
        return description;
    }

    /** Gán mô tả món. */
    public void setDescription(String description) {
        this.description = description;
    }

    /** Lấy đường dẫn hình ảnh của món. */
    public String getImageUrl() {
        return imageUrl;
    }

    /** Gán đường dẫn hình ảnh của món. */
    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    /** Lấy trạng thái còn bán của món. */
    public Boolean getIsAvailable() {
        return isAvailable;
    }

    /** Gán trạng thái còn bán của món. */
    public void setIsAvailable(Boolean isAvailable) {
        this.isAvailable = isAvailable;
    }

    /** Lấy danh mục chứa món. */
    public Category getCategory() {
        return category;
    }

    /** Gán danh mục chứa món. */
    public void setCategory(Category category) {
        this.category = category;
    }
}
