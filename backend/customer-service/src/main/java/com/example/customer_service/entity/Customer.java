package com.example.customer_service.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Thực thể đại diện cho khách hàng và thông tin hạng thành viên.
 */
@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, unique = true, length = 20)
    private String phoneNumber;

    @Column(length = 100)
    private String email;

    @Column(length = 255)
    private String address;

    @Column(nullable = false)
    private Integer loyaltyPoints = 0;

    @Column(nullable = false, length = 30)
    private String membershipTier = "BRONZE"; // BRONZE, SILVER, GOLD, DIAMOND

    private LocalDateTime createdAt;

    /** Khởi tạo khách hàng mặc định với thời gian tạo hiện tại. */
    public Customer() {
        this.createdAt = LocalDateTime.now();
    }

    /** Khởi tạo khách hàng với đầy đủ thông tin. */
    public Customer(Long id, String fullName, String phoneNumber, String email, String address, Integer loyaltyPoints, String membershipTier) {
        this.id = id;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.address = address;
        this.loyaltyPoints = loyaltyPoints != null ? loyaltyPoints : 0;
        this.membershipTier = membershipTier != null ? membershipTier : "BRONZE";
        this.createdAt = LocalDateTime.now();
    }

    /** Thiết lập giá trị mặc định trước khi lưu thực thể vào cơ sở dữ liệu. */
    @PrePersist
    public void prePersist() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
        if (this.loyaltyPoints == null) {
            this.loyaltyPoints = 0;
        }
        if (this.membershipTier == null || this.membershipTier.isBlank()) {
            this.membershipTier = "BRONZE";
        }
    }

    /** Lấy ID khách hàng. */
    public Long getId() {
        return id;
    }

    /** Gán ID khách hàng. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Lấy họ tên khách hàng. */
    public String getFullName() {
        return fullName;
    }

    /** Gán họ tên khách hàng. */
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    /** Lấy số điện thoại khách hàng. */
    public String getPhoneNumber() {
        return phoneNumber;
    }

    /** Gán số điện thoại khách hàng. */
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    /** Lấy địa chỉ email khách hàng. */
    public String getEmail() {
        return email;
    }

    /** Gán địa chỉ email khách hàng. */
    public void setEmail(String email) {
        this.email = email;
    }

    /** Lấy địa chỉ liên hệ của khách hàng. */
    public String getAddress() {
        return address;
    }

    /** Gán địa chỉ liên hệ của khách hàng. */
    public void setAddress(String address) {
        this.address = address;
    }

    /** Lấy điểm tích lũy hiện tại của khách hàng. */
    public Integer getLoyaltyPoints() {
        return loyaltyPoints;
    }

    /** Gán điểm tích lũy và tự động cập nhật hạng thành viên. */
    public void setLoyaltyPoints(Integer loyaltyPoints) {
        this.loyaltyPoints = loyaltyPoints;
        updateMembershipTier();
    }

    /** Lấy hạng thành viên hiện tại. */
    public String getMembershipTier() {
        return membershipTier;
    }

    /** Gán hạng thành viên. */
    public void setMembershipTier(String membershipTier) {
        this.membershipTier = membershipTier;
    }

    /** Lấy thời điểm tạo hồ sơ khách hàng. */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** Gán thời điểm tạo hồ sơ khách hàng. */
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    /** Cộng điểm tích lũy và cập nhật lại hạng thành viên tương ứng. */
    public void addPoints(int points) {
        this.loyaltyPoints = (this.loyaltyPoints == null ? 0 : this.loyaltyPoints) + points;
        updateMembershipTier();
    }

    private void updateMembershipTier() {
        int pts = this.loyaltyPoints != null ? this.loyaltyPoints : 0;
        if (pts >= 1000) {
            this.membershipTier = "DIAMOND";
        } else if (pts >= 500) {
            this.membershipTier = "GOLD";
        } else if (pts >= 200) {
            this.membershipTier = "SILVER";
        } else {
            this.membershipTier = "BRONZE";
        }
    }
}
