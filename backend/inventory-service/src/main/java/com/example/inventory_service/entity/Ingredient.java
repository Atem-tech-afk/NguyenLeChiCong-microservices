package com.example.inventory_service.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity biểu diễn nguyên liệu trong kho (bảng ingredients).
 */
@Entity
@Table(name = "ingredients")
public class Ingredient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 30)
    private String unit; // g, ml, shot, pack, can, kg

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal stockQuantity = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal minStockAlert = BigDecimal.ZERO;

    @Column(precision = 12, scale = 2)
    private BigDecimal costPrice;

    private LocalDateTime lastUpdated;

    /** Khởi tạo nguyên liệu mặc định với thời gian cập nhật hiện tại. */
    public Ingredient() {
        this.lastUpdated = LocalDateTime.now();
    }

    /** Khởi tạo nguyên liệu với đầy đủ thông tin tồn kho và giá vốn. */
    public Ingredient(Long id, String name, String unit, BigDecimal stockQuantity, BigDecimal minStockAlert, BigDecimal costPrice) {
        this.id = id;
        this.name = name;
        this.unit = unit;
        this.stockQuantity = stockQuantity != null ? stockQuantity : BigDecimal.ZERO;
        this.minStockAlert = minStockAlert != null ? minStockAlert : BigDecimal.ZERO;
        this.costPrice = costPrice;
        this.lastUpdated = LocalDateTime.now();
    }

    /** Cập nhật thời điểm chỉnh sửa trước khi lưu hoặc cập nhật bản ghi. */
    @PrePersist
    @PreUpdate
    public void onUpdate() {
        this.lastUpdated = LocalDateTime.now();
    }

    /** Lấy ID nguyên liệu. */
    public Long getId() {
        return id;
    }

    /** Gán ID nguyên liệu. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Lấy tên nguyên liệu. */
    public String getName() {
        return name;
    }

    /** Gán tên nguyên liệu. */
    public void setName(String name) {
        this.name = name;
    }

    /** Lấy đơn vị tính của nguyên liệu. */
    public String getUnit() {
        return unit;
    }

    /** Gán đơn vị tính của nguyên liệu. */
    public void setUnit(String unit) {
        this.unit = unit;
    }

    /** Lấy số lượng tồn kho hiện tại. */
    public BigDecimal getStockQuantity() {
        return stockQuantity;
    }

    /** Gán số lượng tồn kho hiện tại. */
    public void setStockQuantity(BigDecimal stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    /** Lấy ngưỡng cảnh báo tồn kho tối thiểu. */
    public BigDecimal getMinStockAlert() {
        return minStockAlert;
    }

    /** Gán ngưỡng cảnh báo tồn kho tối thiểu. */
    public void setMinStockAlert(BigDecimal minStockAlert) {
        this.minStockAlert = minStockAlert;
    }

    /** Lấy giá vốn đơn vị của nguyên liệu. */
    public BigDecimal getCostPrice() {
        return costPrice;
    }

    /** Gán giá vốn đơn vị của nguyên liệu. */
    public void setCostPrice(BigDecimal costPrice) {
        this.costPrice = costPrice;
    }

    /** Lấy thời điểm cập nhật gần nhất. */
    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    /** Gán thời điểm cập nhật gần nhất. */
    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}
