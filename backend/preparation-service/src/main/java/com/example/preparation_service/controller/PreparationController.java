package com.example.preparation_service.controller;

import com.example.preparation_service.dto.PreparationTicketRequest;
import com.example.preparation_service.entity.PreparationTicket;
import com.example.preparation_service.service.PreparationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST Controller xử lý các API phiếu pha chế và hàng đợi Barista (preparation-service).
 */
@RestController
@RequestMapping("/api/preparations")
public class PreparationController {

    private final PreparationService preparationService;

    public PreparationController(PreparationService preparationService) {
        this.preparationService = preparationService;
    }

    /** Lấy toàn bộ danh sách phiếu pha chế. */
    @GetMapping
    public List<PreparationTicket> getAll() {
        return preparationService.getAllTickets();
    }

    /** Lấy thông tin phiếu pha chế theo ID. */
    @GetMapping("/{id}")
    public ResponseEntity<PreparationTicket> getById(@PathVariable Long id) {
        return preparationService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** Lấy thông tin phiếu pha chế theo ID đơn hàng. */
    @GetMapping("/order/{orderId}")
    public ResponseEntity<PreparationTicket> getByOrderId(@PathVariable Long orderId) {
        return preparationService.getByOrderId(orderId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** Lấy danh sách các phiếu đang chờ hoặc đang pha chế trong hàng đợi. */
    @GetMapping("/queue")
    public List<PreparationTicket> getQueue() {
        return preparationService.getActiveQueue();
    }

    /** Tạo mới một phiếu pha chế từ yêu cầu của đơn hàng. */
    @PostMapping
    public ResponseEntity<PreparationTicket> create(@Valid @RequestBody PreparationTicketRequest request) {
        PreparationTicket ticket = new PreparationTicket(
                null,
                request.orderId(),
                request.orderCode(),
                request.itemsSummary(),
                request.status(),
                request.baristaId(),
                request.baristaName(),
                request.note()
        );
        PreparationTicket created = preparationService.create(ticket);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /** Phân công Barista phụ trách phiếu pha chế theo ID. */
    @PutMapping("/{id}/assign")
    public ResponseEntity<PreparationTicket> assignBarista(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        Long baristaId = payload.get("baristaId") != null ? Long.valueOf(payload.get("baristaId").toString()) : null;
        String baristaName = (String) payload.get("baristaName");
        return preparationService.assignBarista(id, baristaId, baristaName)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** Cập nhật trạng thái phiếu pha chế (WAITING, BREWING, COMPLETED, CANCELLED). */
    @RequestMapping(value = "/{id}/status", method = {RequestMethod.PATCH, RequestMethod.PUT})
    public ResponseEntity<PreparationTicket> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        String status = payload.get("status");
        if (status == null || status.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        return preparationService.updateStatus(id, status)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** Xóa phiếu pha chế theo ID. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (preparationService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
