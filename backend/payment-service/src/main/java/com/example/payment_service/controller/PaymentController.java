package com.example.payment_service.controller;

import com.example.payment_service.entity.Payment;
import com.example.payment_service.entity.ShiftClosing;
import com.example.payment_service.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "*")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping
    public List<Payment> getAllPayments() {
        return paymentService.getAllPayments();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Payment> getPaymentById(@PathVariable Long id) {
        return paymentService.getPaymentById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/order/{orderId}")
    public List<Payment> getPaymentsByOrderId(@PathVariable Long orderId) {
        return paymentService.getPaymentsByOrderId(orderId);
    }

    @PostMapping("/pay")
    public ResponseEntity<Payment> pay(@RequestBody Payment payment) {
        Payment created = paymentService.processPayment(payment);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/{id}/refund")
    public ResponseEntity<Payment> refund(@PathVariable Long id, @RequestBody(required = false) Map<String, String> payload) {
        String reason = payload != null ? payload.get("reason") : null;
        return paymentService.refundPayment(id, reason)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/shift/close")
    public ResponseEntity<ShiftClosing> closeShift(@RequestBody ShiftClosing shiftClosing) {
        ShiftClosing saved = paymentService.recordShiftClosing(shiftClosing);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/shift/history")
    public List<ShiftClosing> getShiftHistory() {
        return paymentService.getAllShiftClosings();
    }
}
