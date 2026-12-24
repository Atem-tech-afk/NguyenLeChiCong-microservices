package com.example.preparation_service.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Entity ánh xạ bảng preparation_tickets lưu thông tin phiếu pha chế tại quầy Barista.
 */
@Entity
@Table(name = "preparation_tickets")
public class PreparationTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long orderId;

    @Column(nullable = false, length = 50)
    private String orderCode;

    @Column(length = 2000)
    private String itemsSummary;

    @Column(nullable = false, length = 30)
    private String status = "WAITING"; // WAITING, BREWING, COMPLETED, CANCELLED

    private Long baristaId;

    @Column(length = 100)
    private String baristaName;

    @Column(length = 255)
    private String note;

    private LocalDateTime receivedTime;
    private LocalDateTime startTime;
    private LocalDateTime completedTime;

    /** Khởi tạo phiếu pha chế mặc định với thời gian tiếp nhận hiện tại. */
    public PreparationTicket() {
        this.receivedTime = LocalDateTime.now();
    }

    /** Khởi tạo đầy đủ thông tin phiếu pha chế. */
    public PreparationTicket(Long id, Long orderId, String orderCode, String itemsSummary, String status, Long baristaId, String baristaName, String note) {
        this.id = id;
        this.orderId = orderId;
        this.orderCode = orderCode;
        this.itemsSummary = itemsSummary;
        this.status = status != null ? status : "WAITING";
        this.baristaId = baristaId;
        this.baristaName = baristaName;
        this.note = note;
        this.receivedTime = LocalDateTime.now();
    }

    /** Tự động gán thời gian tiếp nhận và trạng thái mặc định WAITING trước khi lưu. */
    @PrePersist
    public void prePersist() {
        if (this.receivedTime == null) {
            this.receivedTime = LocalDateTime.now();
        }
        if (this.status == null || this.status.isBlank()) {
            this.status = "WAITING";
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getItemsSummary() {
        return itemsSummary;
    }

    public void setItemsSummary(String itemsSummary) {
        this.itemsSummary = itemsSummary;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getBaristaId() {
        return baristaId;
    }

    public void setBaristaId(Long baristaId) {
        this.baristaId = baristaId;
    }

    public String getBaristaName() {
        return baristaName;
    }

    public void setBaristaName(String baristaName) {
        this.baristaName = baristaName;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public LocalDateTime getReceivedTime() {
        return receivedTime;
    }

    public void setReceivedTime(LocalDateTime receivedTime) {
        this.receivedTime = receivedTime;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getCompletedTime() {
        return completedTime;
    }

    public void setCompletedTime(LocalDateTime completedTime) {
        this.completedTime = completedTime;
    }
}
