package com.example.order_service.messaging;

import com.example.order_service.config.RabbitMQConfig;
import com.example.order_service.dto.EmailMessage;
import com.example.order_service.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Consumer lắng nghe hàng đợi email từ RabbitMQ và kích hoạt gửi email.
 */
@Component
public class EmailConsumer {

    private static final Logger log = LoggerFactory.getLogger(EmailConsumer.class);

    private final EmailService emailService;

    /**
     * Khởi tạo {@link EmailConsumer} với service gửi email.
     *
     * @param emailService service thực hiện gửi email
     */
    public EmailConsumer(EmailService emailService) {
        this.emailService = emailService;
    }

    /**
     * Nhận message email JSON từ RabbitMQ và gọi xử lý gửi email.
     *
     * @param message thông điệp email nhận từ hàng đợi
     * @throws InterruptedException nếu quá trình gửi email bị gián đoạn
     */
    @RabbitListener(queues = RabbitMQConfig.QUEUE_NAME)
    public void receiveMessage(EmailMessage message) throws InterruptedException {
        log.info("Nhận Message JSON: to={}, subject={}", message.to(), message.subject());
        log.debug("Consumer Thread: {}", Thread.currentThread().getName());
        emailService.sendEmail();
    }
}
