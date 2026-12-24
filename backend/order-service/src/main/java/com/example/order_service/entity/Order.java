package com.example.order_service.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity đại diện cho bảng đơn hàng ({@code orders}) trong cơ sở dữ liệu.
 */
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String orderCode;

    @Column(nullable = false, length = 100)
    private String customerName;

    @Column(length = 20)
    private String customerPhone;

    private LocalDateTime orderDate;

    @Column(length = 30)
    private String status = "PENDING";

    @Column(precision = 12, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JsonManagedReference
    private List<OrderItem> items = new ArrayList<>();

    /** Khởi tạo đơn hàng mặc định với thời gian tạo hiện tại. */
    public Order() {
        this.orderDate = LocalDateTime.now();
    }

    /**
     * Khởi tạo đơn hàng với đầy đủ thông tin cơ bản.
     *
     * @param id mã định danh đơn hàng
     * @param orderCode mã đơn hàng
     * @param customerName tên khách hàng
     * @param customerPhone số điện thoại khách hàng
     * @param orderDate thời điểm tạo đơn
     * @param status trạng thái đơn hàng
     * @param totalAmount tổng tiền đơn hàng
     */
    public Order(Long id, String orderCode, String customerName, String customerPhone, LocalDateTime orderDate, String status, BigDecimal totalAmount) {
        this.id = id;
        this.orderCode = orderCode;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.orderDate = orderDate != null ? orderDate : LocalDateTime.now();
        this.status = status != null ? status : "PENDING";
        this.totalAmount = totalAmount != null ? totalAmount : BigDecimal.ZERO;
    }

    /** Tự động gán ngày tạo và mã đơn hàng nếu chưa có trước khi lưu vào CSDL. */
    @PrePersist
    public void prePersist() {
        if (this.orderDate == null) {
            this.orderDate = LocalDateTime.now();
        }
        if (this.orderCode == null || this.orderCode.isBlank()) {
            this.orderCode = "ORD-" + System.currentTimeMillis();
        }
    }

    /** Lấy mã định danh đơn hàng. */
    public Long getId() {
        return id;
    }

    /** Gán mã định danh đơn hàng. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Lấy mã đơn hàng. */
    public String getOrderCode() {
        return orderCode;
    }

    /** Gán mã đơn hàng. */
    public void setOrderCode(String orderCode) {
        this.orderCode = orderCode;
    }

    /** Lấy tên khách hàng. */
    public String getCustomerName() {
        return customerName;
    }

    /** Gán tên khách hàng. */
    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    /** Lấy số điện thoại khách hàng. */
    public String getCustomerPhone() {
        return customerPhone;
    }

    /** Gán số điện thoại khách hàng. */
    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    /** Lấy thời điểm tạo đơn hàng. */
    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    /** Gán thời điểm tạo đơn hàng. */
    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    /** Lấy trạng thái đơn hàng. */
    public String getStatus() {
        return status;
    }

    /** Gán trạng thái đơn hàng. */
    public void setStatus(String status) {
        this.status = status;
    }

    /** Lấy tổng giá trị đơn hàng. */
    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    /** Gán tổng giá trị đơn hàng. */
    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    /** Lấy danh sách các món trong đơn hàng. */
    public List<OrderItem> getItems() {
        return items;
    }

    /** Gán danh sách các món cho đơn hàng. */
    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    /**
     * Thêm một dòng món vào đơn hàng và thiết lập liên kết hai chiều.
     *
     * @param item dòng món cần thêm
     */
    public void addItem(OrderItem item) {
        items.add(item);
        item.setOrder(this);
    }
}
