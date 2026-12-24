package com.example.employee_service.exception;

/**
 * Ngoại lệ được ném ra khi không tìm thấy tài nguyên nhân viên hoặc ca làm việc yêu cầu.
 */
public class ResourceNotFoundException extends RuntimeException {
    /** Khởi tạo ngoại lệ với thông báo lỗi chi tiết. */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
