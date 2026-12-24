package com.example.customer_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO tiếp nhận dữ liệu đầu vào khi tạo hoặc cập nhật khách hàng.
 */
public record CustomerRequest(
        @NotBlank(message = "Họ tên khách hàng không được để trống")
        @Size(max = 100, message = "Họ tên tối đa 100 ký tự")
        String fullName,

        @NotBlank(message = "Số điện thoại không được để trống")
        @Size(max = 20, message = "Số điện thoại tối đa 20 ký tự")
        String phoneNumber,

        @Email(message = "Email không đúng định dạng")
        @Size(max = 100, message = "Email tối đa 100 ký tự")
        String email,

        @Size(max = 255, message = "Địa chỉ tối đa 255 ký tự")
        String address,

        @Min(value = 0, message = "Điểm tích lũy không được âm")
        Integer loyaltyPoints,

        @Size(max = 30, message = "Hạng thành viên tối đa 30 ký tự")
        String membershipTier
) {}
