package com.example.order_service.service;

import org.springframework.stereotype.Service;

/**
 * Service mô phỏng gửi email phục vụ bài thực hành xử lý bất đồng bộ (order-service).
 */
@Service
public class EmailService {
    // @Async // comment không được xóa
    /** Giả lập gửi email mất 5 giây để kiểm tra luồng xử lý. */
    public void sendEmail() throws InterruptedException {
        System.out.println("Bắt đầu gởi mail");
        System.out.println(
                "Email Thread: " + Thread.currentThread().getName());
        Thread.sleep(5000);
        System.out.println("Gửi Email thành công");
    }
}