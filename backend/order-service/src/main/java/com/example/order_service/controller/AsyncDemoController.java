package com.example.order_service.controller;

import com.example.order_service.dto.EmailMessage;
import com.example.order_service.messaging.EmailProducer;
import org.springframework.web.bind.annotation.*;

/**
 * Controller minh họa xử lý đặt hàng bất đồng bộ qua RabbitMQ.
 */
@RestController
@RequestMapping("/api/demo")
public class AsyncDemoController {

    private final EmailProducer emailProducer;

    /**
     * Khởi tạo {@link AsyncDemoController} với producer gửi email.
     *
     * @param emailProducer thành phần gửi message email vào RabbitMQ
     */
    public AsyncDemoController(EmailProducer emailProducer) {
        this.emailProducer = emailProducer;
    }

    /**
     * Mô phỏng tạo đơn hàng và đẩy yêu cầu gửi email xác nhận vào hàng đợi RabbitMQ.
     *
     * @param emailMessage nội dung email tùy chọn gửi kèm yêu cầu
     * @return thông báo đặt hàng thành công
     * @throws InterruptedException nếu luồng xử lý bị gián đoạn khi mô phỏng độ trễ
     */
    @PostMapping("/order")
    public String createOrder(@RequestBody(required = false) EmailMessage emailMessage) throws InterruptedException {
        System.out.println("Bắt đầu đặt hàng");
        System.out.println("Request Thread: " + Thread.currentThread().getName());
        Thread.sleep(1000); // Mô phỏng xử lý đơn hàng
        System.out.println("Lưu đơn hàng thành công");
        // emailService.sendEmail(); // comment không được xóa
        EmailMessage payload = emailMessage != null
                ? emailMessage
                : new EmailMessage("customer@example.com", "Xác nhận đơn hàng", "Gửi Email xác nhận đơn hàng");
        emailProducer.sendMessage(payload);
        System.out.println("Trả Response cho Client");
        return "Đặt hàng thành công";
    }
}
