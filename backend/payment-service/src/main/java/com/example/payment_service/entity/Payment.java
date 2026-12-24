package com.example.payment_service.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity ánh xạ bảng payments lưu thông tin giao dịch thanh toán.
 */
@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String paymentCode;

    @Column(nullable = false)
    private Long orderId;

    @Column(length = 50)
    private String orderCode;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 30)
    private String paymentMethod; // CASH, BANK_TRANSFER, MOMO, VNPAY, CREDIT_CARD

    @Column(nullable = false, length = 30)
    private String status = "SUCCESS"; // PENDING, SUCCESS, FAILED, REFUNDED

    @Column(length = 100)
    private String transactionReference;

    private Long cashierId;

    private LocalDateTime createdAt;

    /** Khởi tạo giao dịch mặc định với thời gian tạo hiện tại. */
    public Payment() {
        this.createdAt = LocalDateTime.now();
    }

    /** Khởi tạo đầy đủ thông tin giao dịch thanh toán. */
    public Payment(Long id, String paymentCode, Long orderId, String orderCode, BigDecimal amount, String paymentMethod, String status, String transactionReference, Long cashierId) {
        this.id = id;
        this.paymentCode = paymentCode;
        this.orderId = orderId;
        this.orderCode = orderCode;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.status = status != null ? status : "SUCCESS";
        this.transactionReference = transactionReference;
        this.cashierId = cashierId;
        this.createdAt = LocalDateTime.now();
    }

    /** Tự động gán thời gian tạo và mã thanh toán trước khi lưu vào cơ sở dữ liệu. */
    @PrePersist
    public void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.paymentCode == null || this.paymentCode.isBlank()) {
            this.paymentCode = "PAY-" + System.currentTimeMillis();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getPaymentCode() {
        return paymentCode;
    }

    public void setPaymentCode(String paymentCode) {
        this.paymentCode = paymentCode;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getOrderCode() {
        return orderCode;
    }

    public void setOrderCode(String orderCode) {
        this.orderCode = orderCode;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    public void setTransactionReference(String transactionReference) {
        this.transactionReference = transactionReference;
    }

    public Long getCashierId() {
        return cashierId;
    }

    public void setCashierId(Long cashierId) {
        this.cashierId = cashierId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
