package com.example.payment_service.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * DTO nhận dữ liệu yêu cầu thanh toán từ client kèm ràng buộc kiểm tra hợp lệ.
 */
public record PaymentRequest(
        @NotNull(message = "orderId không được để trống")
        Long orderId,

        @Size(max = 50, message = "Mã đơn hàng tối đa 50 ký tự")
        String orderCode,

        @NotNull(message = "Số tiền thanh toán không được để trống")
        @DecimalMin(value = "0.0", inclusive = false, message = "Số tiền thanh toán phải lớn hơn 0")
        BigDecimal amount,

        @NotBlank(message = "Phương thức thanh toán không được để trống")
        @Size(max = 30, message = "Phương thức thanh toán tối đa 30 ký tự")
        String paymentMethod,

        @Size(max = 30, message = "Trạng thái tối đa 30 ký tự")
        String status,

        @Size(max = 100, message = "Mã giao dịch tối đa 100 ký tự")
        String transactionReference,

        Long cashierId
) {}
