package com.example.employee_service.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "employees")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String employeeCode;

    @Column(nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, length = 20)
    private String phoneNumber;

    @Column(length = 100)
    private String email;

    @Column(nullable = false, length = 30)
    private String role = "BARISTA"; // ADMIN, MANAGER, CASHIER, BARISTA

    @Column(nullable = false, length = 20)
    private String status = "ACTIVE"; // ACTIVE, INACTIVE, LOCKED

    @Column(precision = 12, scale = 2)
    private BigDecimal hourlySalary;

    private LocalDate joinedDate;

    public Employee() {
        this.joinedDate = LocalDate.now();
    }

    public Employee(Long id, String employeeCode, String fullName, String phoneNumber, String email, String role, String status, BigDecimal hourlySalary, LocalDate joinedDate) {
        this.id = id;
        this.employeeCode = employeeCode;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.role = role != null ? role : "BARISTA";
        this.status = status != null ? status : "ACTIVE";
        this.hourlySalary = hourlySalary;
        this.joinedDate = joinedDate != null ? joinedDate : LocalDate.now();
    }

    @PrePersist
    public void prePersist() {
        if (this.joinedDate == null) {
            this.joinedDate = LocalDate.now();
        }
        if (this.employeeCode == null || this.employeeCode.isBlank()) {
            this.employeeCode = "EMP-" + System.currentTimeMillis();
        }
        if (this.role == null || this.role.isBlank()) {
            this.role = "BARISTA";
        }
        if (this.status == null || this.status.isBlank()) {
            this.status = "ACTIVE";
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getEmployeeCode() {
        return employeeCode;
    }

    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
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

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public BigDecimal getHourlySalary() {
        return hourlySalary;
    }

    public void setHourlySalary(BigDecimal hourlySalary) {
        this.hourlySalary = hourlySalary;
    }

    public LocalDate getJoinedDate() {
        return joinedDate;
    }

    public void setJoinedDate(LocalDate joinedDate) {
        this.joinedDate = joinedDate;
    }
}
