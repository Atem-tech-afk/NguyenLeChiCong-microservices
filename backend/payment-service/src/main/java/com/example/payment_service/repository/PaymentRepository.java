package com.example.payment_service.repository;

import com.example.payment_service.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository JPA truy vấn dữ liệu giao dịch thanh toán.
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    /** Tìm giao dịch thanh toán theo mã giao dịch. */
    Optional<Payment> findByPaymentCode(String paymentCode);
    /** Lấy danh sách giao dịch thanh toán theo ID đơn hàng. */
    List<Payment> findByOrderId(Long orderId);
}
