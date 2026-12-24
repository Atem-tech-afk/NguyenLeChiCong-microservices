package com.example.order_service.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.util.HashMap;
import java.util.Map;

/**
 * Bộ xử lý ngoại lệ toàn cục cho các controller trong order-service.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Xử lý lỗi không tìm thấy dữ liệu nội bộ (404 Not Found)
    /**
     * Xử lý ngoại lệ không tìm thấy tài nguyên nội bộ (HTTP 404).
     *
     * @param ex ngoại lệ không tìm thấy dữ liệu
     * @return phản hồi chứa thông báo lỗi
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(ResourceNotFoundException ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", ex.getMessage()));
    }

    // Xử lý lỗi Validation (400 Bad Request)
    /**
     * Xử lý ngoại lệ kiểm tra hợp lệ dữ liệu đầu vào (HTTP 400).
     *
     * @param ex ngoại lệ validation của Spring
     * @return phản hồi chứa thông báo chung và chi tiết lỗi từng trường
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(), error.getDefaultMessage())
        );
        return ResponseEntity
                .badRequest()
                .body(Map.of(
                        "message", "Dữ liệu không hợp lệ",
                        "errors", errors
                ));
    }

    // Xử lý khi Service phụ thuộc chưa khởi động hoặc không kết nối được (503 Service Unavailable)
    /**
     * Xử lý ngoại lệ khi không thể kết nối đến service phụ thuộc (HTTP 503).
     *
     * @param ex ngoại lệ kết nối tài nguyên
     * @return phản hồi báo dịch vụ tạm thời không khả dụng
     */
    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<Map<String, String>> handleServiceUnavailable(ResourceAccessException ex) {
        log.error("Không thể kết nối đến Service phụ thuộc", ex);
        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Map.of("message", "Không thể kết nối đến Service phụ thuộc"));
    }

    // Xử lý khi Service phụ thuộc trả về lỗi 404 (404 Not Found)
    /**
     * Xử lý ngoại lệ khi service phụ thuộc trả về HTTP 404.
     *
     * @param ex ngoại lệ HTTP 404 từ RestClient
     * @return phản hồi không tìm thấy dữ liệu ở service phụ thuộc
     */
    @ExceptionHandler(HttpClientErrorException.NotFound.class)
    public ResponseEntity<Map<String, String>> handleRemoteNotFound(HttpClientErrorException.NotFound ex) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of("message", "Không tìm thấy dữ liệu tại Service phụ thuộc"));
    }

    // Xử lý khi Service phụ thuộc trả về lỗi không mong đợi (502 Bad Gateway)
    /**
     * Xử lý ngoại lệ khi service phụ thuộc trả về lỗi máy chủ 5xx (HTTP 502).
     *
     * @param ex ngoại lệ HTTP 5xx từ RestClient
     * @return phản hồi lỗi cổng trung gian (Bad Gateway)
     */
    @ExceptionHandler(HttpServerErrorException.class)
    public ResponseEntity<Map<String, String>> handleRemoteServerError(HttpServerErrorException ex) {
        log.error("Service phụ thuộc trả về lỗi: status={}", ex.getStatusCode(), ex);
        return ResponseEntity
                .status(HttpStatus.BAD_GATEWAY)
                .body(Map.of("message", "Service phụ thuộc trả về lỗi không mong đợi"));
    }

    // Xử lý các lỗi ngoại lệ chung khác (500)
    /**
     * Xử lý các ngoại lệ hệ thống chung chưa được phân loại (HTTP 500).
     *
     * @param ex ngoại lệ phát sinh
     * @return phản hồi lỗi nội bộ hệ thống
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneralException(Exception ex) {
        log.error("Lỗi hệ thống nội bộ tại order-service", ex);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", "Đã xảy ra lỗi hệ thống nội bộ. Vui lòng thử lại sau."));
    }
}
