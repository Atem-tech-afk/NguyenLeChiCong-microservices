package com.example.payment_service.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entity ánh xạ bảng shift_closings lưu biên bản chốt ca của thu ngân.
 */
@Entity
@Table(name = "shift_closings")
public class ShiftClosing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long cashierId;

    @Column(length = 100)
    private String cashierName;

    @Column(nullable = false)
    private LocalDate shiftDate;

    private Integer totalOrders = 0;

    @Column(precision = 12, scale = 2)
    private BigDecimal totalCash = BigDecimal.ZERO;

    @Column(precision = 12, scale = 2)
    private BigDecimal totalBanking = BigDecimal.ZERO;

    @Column(precision = 12, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(length = 255)
    private String closingNote;

    private LocalDateTime closedAt;

    /** Khởi tạo biên bản chốt ca mặc định theo ngày và giờ hiện tại. */
    public ShiftClosing() {
        this.shiftDate = LocalDate.now();
        this.closedAt = LocalDateTime.now();
    }

    /** Khởi tạo biên bản chốt ca với đầy đủ số liệu doanh thu và ghi chú. */
    public ShiftClosing(Long id, Long cashierId, String cashierName, LocalDate shiftDate, Integer totalOrders, BigDecimal totalCash, BigDecimal totalBanking, BigDecimal totalAmount, String closingNote) {
        this.id = id;
        this.cashierId = cashierId;
        this.cashierName = cashierName;
        this.shiftDate = shiftDate != null ? shiftDate : LocalDate.now();
        this.totalOrders = totalOrders != null ? totalOrders : 0;
        this.totalCash = totalCash != null ? totalCash : BigDecimal.ZERO;
        this.totalBanking = totalBanking != null ? totalBanking : BigDecimal.ZERO;
        this.totalAmount = totalAmount != null ? totalAmount : BigDecimal.ZERO;
        this.closingNote = closingNote;
        this.closedAt = LocalDateTime.now();
    }

    /** Đảm bảo ngày chốt ca và thời gian đóng ca được gán trước khi lưu. */
    @PrePersist
    public void prePersist() {
        if (this.shiftDate == null) {
            this.shiftDate = LocalDate.now();
        }
        if (this.closedAt == null) {
            this.closedAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCashierId() {
        return cashierId;
    }

    public void setCashierId(Long cashierId) {
        this.cashierId = cashierId;
    }

    public String getCashierName() {
        return cashierName;
    }

    public void setCashierName(String cashierName) {
        this.cashierName = cashierName;
    }

    public LocalDate getShiftDate() {
        return shiftDate;
    }

    public void setShiftDate(LocalDate shiftDate) {
        this.shiftDate = shiftDate;
    }

    public Integer getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(Integer totalOrders) {
        this.totalOrders = totalOrders;
    }

    public BigDecimal getTotalCash() {
        return totalCash;
    }

    public void setTotalCash(BigDecimal totalCash) {
        this.totalCash = totalCash;
    }

    public BigDecimal getTotalBanking() {
        return totalBanking;
    }

    public void setTotalBanking(BigDecimal totalBanking) {
        this.totalBanking = totalBanking;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getClosingNote() {
        return closingNote;
    }

    public void setClosingNote(String closingNote) {
        this.closingNote = closingNote;
    }

    public LocalDateTime getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(LocalDateTime closedAt) {
        this.closedAt = closedAt;
    }
}
