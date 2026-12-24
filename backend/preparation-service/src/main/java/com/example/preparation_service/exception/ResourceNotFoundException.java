package com.example.preparation_service.exception;

/**
 * Ngoại lệ ném ra khi không tìm thấy phiếu pha chế tương ứng.
 */
public class ResourceNotFoundException extends RuntimeException {
    /** Khởi tạo ngoại lệ với thông báo lỗi chi tiết. */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
