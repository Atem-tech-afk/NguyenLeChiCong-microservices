package com.example.employee_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Điểm khởi chạy chính của dịch vụ quản lý nhân viên và ca làm việc (employee-service).
 */
@SpringBootApplication
public class EmployeeServiceApplication {

    /** Khởi chạy ứng dụng Spring Boot cho employee-service. */
    public static void main(String[] args) {
        SpringApplication.run(EmployeeServiceApplication.class, args);
    }
}
