package com.example.preparation_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Lớp khởi chạy ứng dụng Spring Boot cho Preparation Service.
 */
@SpringBootApplication
public class PreparationServiceApplication {

    /**
     * Điểm khởi đầu chạy microservice quản lý pha chế.
     */
    public static void main(String[] args) {
        SpringApplication.run(PreparationServiceApplication.class, args);
    }
}
