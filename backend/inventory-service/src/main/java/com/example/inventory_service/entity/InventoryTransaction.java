package com.example.inventory_service.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity lưu lịch sử giao dịch nhập, xuất, giữ hoặc hoàn tồn kho (bảng inventory_transactions).
 */
@Entity
@Table(name = "inventory_transactions")
public class InventoryTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long ingredientId;

    @Column(nullable = false, length = 150)
    private String ingredientName;

    @Column(nullable = false, length = 30)
    private String type; // IMPORT, EXPORT, HOLD, RESTORE

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal quantity;

    private Long orderId;

    @Column(length = 255)
    private String reason;

    private LocalDateTime createdAt;

    /** Khởi tạo giao dịch kho mặc định với thời gian tạo hiện tại. */
    public InventoryTransaction() {
        this.createdAt = LocalDateTime.now();
    }

    /** Khởi tạo giao dịch kho với đầy đủ thông tin nguyên liệu, loại giao dịch và số lượng. */
    public InventoryTransaction(Long id, Long ingredientId, String ingredientName, String type, BigDecimal quantity, Long orderId, String reason) {
        this.id = id;
        this.ingredientId = ingredientId;
        this.ingredientName = ingredientName;
        this.type = type;
        this.quantity = quantity;
        this.orderId = orderId;
        this.reason = reason;
        this.createdAt = LocalDateTime.now();
    }

    /** Tự động gán thời gian tạo nếu chưa có trước khi lưu bản ghi. */
    @PrePersist
    public void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    /** Lấy ID giao dịch. */
    public Long getId() {
        return id;
    }

    /** Gán ID giao dịch. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Lấy ID nguyên liệu liên quan. */
    public Long getIngredientId() {
        return ingredientId;
    }

    /** Gán ID nguyên liệu liên quan. */
    public void setIngredientId(Long ingredientId) {
        this.ingredientId = ingredientId;
    }

    /** Lấy tên nguyên liệu tại thời điểm giao dịch. */
    public String getIngredientName() {
        return ingredientName;
    }

    /** Gán tên nguyên liệu tại thời điểm giao dịch. */
    public void setIngredientName(String ingredientName) {
        this.ingredientName = ingredientName;
    }

    /** Lấy loại giao dịch (IMPORT, EXPORT, HOLD, RESTORE). */
    public String getType() {
        return type;
    }

    /** Gán loại giao dịch (IMPORT, EXPORT, HOLD, RESTORE). */
    public void setType(String type) {
        this.type = type;
    }

    /** Lấy số lượng nguyên liệu của giao dịch. */
    public BigDecimal getQuantity() {
        return quantity;
    }

    /** Gán số lượng nguyên liệu của giao dịch. */
    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    /** Lấy ID đơn hàng liên quan (nếu có). */
    public Long getOrderId() {
        return orderId;
    }

    /** Gán ID đơn hàng liên quan. */
    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    /** Lấy lý do thực hiện giao dịch. */
    public String getReason() {
        return reason;
    }

    /** Gán lý do thực hiện giao dịch. */
    public void setReason(String reason) {
        this.reason = reason;
    }

    /** Lấy thời điểm tạo giao dịch. */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** Gán thời điểm tạo giao dịch. */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
