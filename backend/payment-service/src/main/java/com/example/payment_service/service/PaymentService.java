package com.example.payment_service.service;

import com.example.payment_service.entity.Payment;
import com.example.payment_service.entity.ShiftClosing;
import com.example.payment_service.repository.PaymentRepository;
import com.example.payment_service.repository.ShiftClosingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service quản lý Giao dịch thanh toán, Hoàn tiền và Chốt ca (payment-service).
 */
@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final ShiftClosingRepository shiftClosingRepository;

    public PaymentService(PaymentRepository paymentRepository, ShiftClosingRepository shiftClosingRepository) {
        this.paymentRepository = paymentRepository;
        this.shiftClosingRepository = shiftClosingRepository;
    }

    /** Lấy toàn bộ danh sách giao dịch thanh toán. */
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    /** Tìm giao dịch thanh toán theo ID. */
    public Optional<Payment> getPaymentById(Long id) {
        return paymentRepository.findById(id);
    }

    /** Lấy danh sách giao dịch thanh toán của một đơn hàng. */
    public List<Payment> getPaymentsByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId);
    }

    /** Xử lý ghi nhận thanh toán mới (tự sinh mã PAY-... và mặc định trạng thái SUCCESS nếu thiếu). */
    @Transactional
    public Payment processPayment(Payment payment) {
        payment.setId(null);
        if (payment.getPaymentCode() == null || payment.getPaymentCode().isBlank()) {
            payment.setPaymentCode("PAY-" + System.currentTimeMillis());
        }
        if (payment.getStatus() == null || payment.getStatus().isBlank()) {
            payment.setStatus("SUCCESS");
        }
        payment.setCreatedAt(LocalDateTime.now());
        return paymentRepository.save(payment);
    }

    /** Hoàn tiền cho giao dịch theo ID và lưu kèm lý do hoàn tiền. */
    @Transactional
    public Optional<Payment> refundPayment(Long id, String reason) {
        return paymentRepository.findById(id).map(payment -> {
            payment.setStatus("REFUNDED");
            if (reason != null && !reason.isBlank()) {
                payment.setTransactionReference((payment.getTransactionReference() != null ? payment.getTransactionReference() + " | " : "") + "Refund reason: " + reason);
            }
            return paymentRepository.save(payment);
        });
    }

    /** Ghi nhận biên bản chốt ca cuối ngày/ca làm việc. */
    @Transactional
    public ShiftClosing recordShiftClosing(ShiftClosing shiftClosing) {
        shiftClosing.setId(null);
        shiftClosing.setClosedAt(LocalDateTime.now());
        return shiftClosingRepository.save(shiftClosing);
    }

    /** Lấy lịch sử toàn bộ các lần chốt ca. */
    public List<ShiftClosing> getAllShiftClosings() {
        return shiftClosingRepository.findAll();
    }
}
