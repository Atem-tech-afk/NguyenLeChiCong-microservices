package com.example.payment_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Lớp khởi chạy ứng dụng Spring Boot cho Payment Service.
 */
@SpringBootApplication
public class PaymentServiceApplication {

    /**
     * Điểm khởi đầu chạy microservice thanh toán.
     */
    public static void main(String[] args) {
        SpringApplication.run(PaymentServiceApplication.class, args);
    }
}
