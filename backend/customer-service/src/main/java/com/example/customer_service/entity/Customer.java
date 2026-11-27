package com.example.customer_service.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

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

    public Customer() {
        this.createdAt = LocalDateTime.now();
    }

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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Integer getLoyaltyPoints() {
        return loyaltyPoints;
    }

    public void setLoyaltyPoints(Integer loyaltyPoints) {
        this.loyaltyPoints = loyaltyPoints;
        updateMembershipTier();
    }

    public String getMembershipTier() {
        return membershipTier;
    }

    public void setMembershipTier(String membershipTier) {
        this.membershipTier = membershipTier;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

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
