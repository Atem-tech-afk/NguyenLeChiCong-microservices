package com.example.menu_service.exception;

/**
 * Ngoại lệ được ném ra khi không tìm thấy tài nguyên yêu cầu trong menu-service.
 */
public class ResourceNotFoundException extends RuntimeException {
    /** Khởi tạo ngoại lệ với thông điệp mô tả lỗi. */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
