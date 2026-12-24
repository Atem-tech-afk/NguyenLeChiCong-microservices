package com.example.order_service.messaging;

import com.example.order_service.config.RabbitMQConfig;
import com.example.order_service.dto.EmailMessage;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * Producer gửi message yêu cầu gửi email vào hàng đợi RabbitMQ.
 */
@Component
public class EmailProducer {

    private final RabbitTemplate rabbitTemplate;

    /**
     * Khởi tạo {@link EmailProducer} với {@link RabbitTemplate}.
     *
     * @param rabbitTemplate đối tượng gửi message RabbitMQ
     */
    public EmailProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * Đẩy message email dạng JSON vào hàng đợi {@code email.queue}.
     *
     * @param message nội dung email cần gửi
     */
    public void sendMessage(EmailMessage message) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.QUEUE_NAME, message);
        System.out.println("Producer - Đã gọi gửi Message JSON: " + message);
    }
}
