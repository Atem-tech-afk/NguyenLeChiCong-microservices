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

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final ShiftClosingRepository shiftClosingRepository;

    public PaymentService(PaymentRepository paymentRepository, ShiftClosingRepository shiftClosingRepository) {
        this.paymentRepository = paymentRepository;
        this.shiftClosingRepository = shiftClosingRepository;
    }

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public Optional<Payment> getPaymentById(Long id) {
        return paymentRepository.findById(id);
    }

    public List<Payment> getPaymentsByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId);
    }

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

    @Transactional
    public ShiftClosing recordShiftClosing(ShiftClosing shiftClosing) {
        shiftClosing.setId(null);
        shiftClosing.setClosedAt(LocalDateTime.now());
        return shiftClosingRepository.save(shiftClosing);
    }

    public List<ShiftClosing> getAllShiftClosings() {
        return shiftClosingRepository.findAll();
    }
}
