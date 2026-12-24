package com.example.inventory_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Lớp khởi chạy ứng dụng Spring Boot cho inventory-service.
 */
@SpringBootApplication
@EnableScheduling
public class InventoryServiceApplication {

    /** Điểm vào chính để khởi động inventory-service. */
    public static void main(String[] args) {
        SpringApplication.run(InventoryServiceApplication.class, args);
    }
}
