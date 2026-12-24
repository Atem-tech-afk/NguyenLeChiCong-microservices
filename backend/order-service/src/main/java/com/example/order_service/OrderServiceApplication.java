package com.example.order_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.web.client.RestClient;

/**
 * Lớp khởi chạy ứng dụng Spring Boot cho order-service.
 */
@SpringBootApplication
@EnableAsync
public class OrderServiceApplication {

    /**
     * Điểm khởi đầu chính của ứng dụng order-service.
     *
     * @param args tham số dòng lệnh
     */
    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }

    /**
     * Tạo bean {@link RestClient.Builder} dùng chung cho giao tiếp HTTP giữa các service.
     *
     * @return đối tượng builder của RestClient
     */
    @Bean
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }
}
