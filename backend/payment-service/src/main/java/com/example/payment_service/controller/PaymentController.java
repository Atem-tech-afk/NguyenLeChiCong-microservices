package com.example.payment_service.controller;

import com.example.payment_service.dto.PaymentRequest;
import com.example.payment_service.entity.Payment;
import com.example.payment_service.entity.ShiftClosing;
import com.example.payment_service.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST Controller xử lý các API thanh toán, hoàn tiền và chốt ca (payment-service).
 */
@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /** Lấy danh sách toàn bộ giao dịch thanh toán. */
    @GetMapping
    public List<Payment> getAllPayments() {
        return paymentService.getAllPayments();
    }

    /** Lấy thông tin chi tiết một giao dịch thanh toán theo ID. */
    @GetMapping("/{id}")
    public ResponseEntity<Payment> getPaymentById(@PathVariable Long id) {
        return paymentService.getPaymentById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** Lấy danh sách giao dịch thanh toán theo ID đơn hàng. */
    @GetMapping("/order/{orderId}")
    public List<Payment> getPaymentsByOrderId(@PathVariable Long orderId) {
        return paymentService.getPaymentsByOrderId(orderId);
    }

    /** Tiếp nhận yêu cầu thanh toán và lưu giao dịch mới. */
    @PostMapping("/pay")
    public ResponseEntity<Payment> pay(@Valid @RequestBody PaymentRequest request) {
        Payment payment = new Payment(
                null,
                null,
                request.orderId(),
                request.orderCode(),
                request.amount(),
                request.paymentMethod(),
                request.status(),
                request.transactionReference(),
                request.cashierId()
        );
        Payment created = paymentService.processPayment(payment);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /** Thực hiện hoàn tiền cho giao dịch theo ID kèm lý do (nếu có). */
    @PostMapping("/{id}/refund")
    public ResponseEntity<Payment> refund(@PathVariable Long id, @RequestBody(required = false) Map<String, String> payload) {
        String reason = payload != null ? payload.get("reason") : null;
        return paymentService.refundPayment(id, reason)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** Ghi nhận biên bản chốt ca làm việc mới. */
    @PostMapping("/shift/close")
    public ResponseEntity<ShiftClosing> closeShift(@RequestBody ShiftClosing shiftClosing) {
        ShiftClosing saved = paymentService.recordShiftClosing(shiftClosing);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /** Lấy lịch sử tất cả các lần chốt ca. */
    @GetMapping("/shift/history")
    public List<ShiftClosing> getShiftHistory() {
        return paymentService.getAllShiftClosings();
    }
}
