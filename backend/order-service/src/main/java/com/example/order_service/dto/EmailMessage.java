package com.example.order_service.dto;

/**
 * DTO chứa thông tin message gửi email qua RabbitMQ.
 *
 * @param to địa chỉ email người nhận
 * @param subject tiêu đề email
 * @param body nội dung email
 */
public record EmailMessage(
        String to,
        String subject,
        String body
) {
}
