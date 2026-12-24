package com.example.customer_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Điểm khởi chạy chính của dịch vụ quản lý khách hàng (customer-service).
 */
@SpringBootApplication
public class CustomerServiceApplication {

    /** Khởi chạy ứng dụng Spring Boot cho customer-service. */
    public static void main(String[] args) {
        SpringApplication.run(CustomerServiceApplication.class, args);
    }
}
