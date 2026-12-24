package com.example.employee_service.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Thực thể đại diện cho nhân viên trong hệ thống.
 */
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

    /** Khởi tạo nhân viên mặc định với ngày vào làm là ngày hiện tại. */
    public Employee() {
        this.joinedDate = LocalDate.now();
    }

    /** Khởi tạo nhân viên với đầy đủ thông tin. */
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

    /** Thiết lập giá trị mặc định trước khi lưu thực thể vào cơ sở dữ liệu. */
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

    /** Lấy ID nhân viên. */
    public Long getId() {
        return id;
    }

    /** Gán ID nhân viên. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Lấy mã nhân viên. */
    public String getEmployeeCode() {
        return employeeCode;
    }

    /** Gán mã nhân viên. */
    public void setEmployeeCode(String employeeCode) {
        this.employeeCode = employeeCode;
    }

    /** Lấy họ tên nhân viên. */
    public String getFullName() {
        return fullName;
    }

    /** Gán họ tên nhân viên. */
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    /** Lấy số điện thoại nhân viên. */
    public String getPhoneNumber() {
        return phoneNumber;
    }

    /** Gán số điện thoại nhân viên. */
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    /** Lấy địa chỉ email nhân viên. */
    public String getEmail() {
        return email;
    }

    /** Gán địa chỉ email nhân viên. */
    public void setEmail(String email) {
        this.email = email;
    }

    /** Lấy vai trò của nhân viên. */
    public String getRole() {
        return role;
    }

    /** Gán vai trò của nhân viên. */
    public void setRole(String role) {
        this.role = role;
    }

    /** Lấy trạng thái làm việc của nhân viên. */
    public String getStatus() {
        return status;
    }

    /** Gán trạng thái làm việc của nhân viên. */
    public void setStatus(String status) {
        this.status = status;
    }

    /** Lấy mức lương theo giờ của nhân viên. */
    public BigDecimal getHourlySalary() {
        return hourlySalary;
    }

    /** Gán mức lương theo giờ của nhân viên. */
    public void setHourlySalary(BigDecimal hourlySalary) {
        this.hourlySalary = hourlySalary;
    }

    /** Lấy ngày vào làm của nhân viên. */
    public LocalDate getJoinedDate() {
        return joinedDate;
    }

    /** Gán ngày vào làm của nhân viên. */
    public void setJoinedDate(LocalDate joinedDate) {
        this.joinedDate = joinedDate;
    }
}
