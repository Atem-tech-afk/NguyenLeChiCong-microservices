package com.example.customer_service.exception;

/**
 * Ngoại lệ được ném ra khi không tìm thấy tài nguyên khách hàng yêu cầu.
 */
public class ResourceNotFoundException extends RuntimeException {
    /** Khởi tạo ngoại lệ với thông báo lỗi chi tiết. */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
