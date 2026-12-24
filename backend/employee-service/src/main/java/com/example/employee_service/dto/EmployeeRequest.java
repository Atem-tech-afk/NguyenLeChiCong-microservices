package com.example.employee_service.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO tiếp nhận dữ liệu đầu vào khi tạo hoặc cập nhật nhân viên.
 */
public record EmployeeRequest(
        @Size(max = 50, message = "Mã nhân viên tối đa 50 ký tự")
        String employeeCode,

        @NotBlank(message = "Họ tên nhân viên không được để trống")
        @Size(max = 100, message = "Họ tên tối đa 100 ký tự")
        String fullName,

        @NotBlank(message = "Số điện thoại không được để trống")
        @Size(max = 20, message = "Số điện thoại tối đa 20 ký tự")
        String phoneNumber,

        @Email(message = "Email không đúng định dạng")
        @Size(max = 100, message = "Email tối đa 100 ký tự")
        String email,

        @Size(max = 30, message = "Vai trò tối đa 30 ký tự")
        String role,

        @Size(max = 20, message = "Trạng thái tối đa 20 ký tự")
        String status,

        @DecimalMin(value = "0.0", message = "Lương theo giờ không được âm")
        BigDecimal hourlySalary,

        LocalDate joinedDate
) {}
