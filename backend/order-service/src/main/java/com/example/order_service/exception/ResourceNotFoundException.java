package com.example.order_service.exception;

/**
 * Ngoại lệ được ném ra khi không tìm thấy tài nguyên yêu cầu trong order-service.
 */
public class ResourceNotFoundException extends RuntimeException {
    /**
     * Khởi tạo ngoại lệ với thông báo lỗi cụ thể.
     *
     * @param message nội dung thông báo lỗi
     */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
