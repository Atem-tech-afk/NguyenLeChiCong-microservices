package com.example.order_service.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import java.math.BigDecimal;

/**
 * Entity đại diện cho bảng chi tiết món trong đơn hàng ({@code order_items}).
 */
@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long menuItemId;

    @Column(nullable = false, length = 150)
    private String itemName;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(precision = 12, scale = 2)
    private BigDecimal subtotal;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    @JsonBackReference
    private Order order;

    /** Khởi tạo đối tượng chi tiết món mặc định. */
    public OrderItem() {
    }

    /**
     * Khởi tạo chi tiết món trong đơn hàng với đầy đủ thông tin.
     *
     * @param id mã định danh dòng món
     * @param menuItemId mã món trong thực đơn
     * @param itemName tên món
     * @param quantity số lượng
     * @param unitPrice đơn giá
     * @param subtotal thành tiền
     * @param order đơn hàng cha
     */
    public OrderItem(Long id, Long menuItemId, String itemName, Integer quantity, BigDecimal unitPrice, BigDecimal subtotal, Order order) {
        this.id = id;
        this.menuItemId = menuItemId;
        this.itemName = itemName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = subtotal;
        this.order = order;
    }

    /** Lấy mã định danh dòng món. */
    public Long getId() {
        return id;
    }

    /** Gán mã định danh dòng món. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Lấy mã món trong thực đơn. */
    public Long getMenuItemId() {
        return menuItemId;
    }

    /** Gán mã món trong thực đơn. */
    public void setMenuItemId(Long menuItemId) {
        this.menuItemId = menuItemId;
    }

    /** Lấy tên món. */
    public String getItemName() {
        return itemName;
    }

    /** Gán tên món. */
    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    /** Lấy số lượng đặt. */
    public Integer getQuantity() {
        return quantity;
    }

    /** Gán số lượng đặt. */
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    /** Lấy đơn giá món. */
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    /** Gán đơn giá món. */
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    /** Lấy thành tiền của dòng món. */
    public BigDecimal getSubtotal() {
        return subtotal;
    }

    /** Gán thành tiền của dòng món. */
    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    /** Lấy đơn hàng chứa dòng món này. */
    public Order getOrder() {
        return order;
    }

    /** Gán đơn hàng chứa dòng món này. */
    public void setOrder(Order order) {
        this.order = order;
    }
}
