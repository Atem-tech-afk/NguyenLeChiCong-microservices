package com.example.preparation_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO nhận dữ liệu tạo phiếu pha chế mới từ client kèm ràng buộc kiểm tra hợp lệ.
 */
public record PreparationTicketRequest(
        @NotNull(message = "orderId không được để trống")
        Long orderId,

        @NotBlank(message = "Mã đơn hàng không được để trống")
        @Size(max = 50, message = "Mã đơn hàng tối đa 50 ký tự")
        String orderCode,

        @Size(max = 2000, message = "Chi tiết món tối đa 2000 ký tự")
        String itemsSummary,

        @Size(max = 30, message = "Trạng thái tối đa 30 ký tự")
        String status,

        Long baristaId,

        @Size(max = 100, message = "Tên barista tối đa 100 ký tự")
        String baristaName,

        @Size(max = 255, message = "Ghi chú tối đa 255 ký tự")
        String note
) {}
