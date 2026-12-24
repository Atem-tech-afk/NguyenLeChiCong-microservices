package com.example.payment_service.exception;

/**
 * Ngoại lệ ném ra khi không tìm thấy tài nguyên thanh toán hoặc chốt ca.
 */
public class ResourceNotFoundException extends RuntimeException {
    /** Khởi tạo ngoại lệ với thông báo lỗi chi tiết. */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
