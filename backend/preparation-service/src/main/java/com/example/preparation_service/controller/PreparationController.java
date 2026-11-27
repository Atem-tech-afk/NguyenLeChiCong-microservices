package com.example.preparation_service.controller;

import com.example.preparation_service.entity.PreparationTicket;
import com.example.preparation_service.service.PreparationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/preparations")
@CrossOrigin(origins = "*")
public class PreparationController {

    private final PreparationService preparationService;

    public PreparationController(PreparationService preparationService) {
        this.preparationService = preparationService;
    }

    @GetMapping
    public List<PreparationTicket> getAll() {
        return preparationService.getAllTickets();
    }

    @GetMapping("/{id}")
    public ResponseEntity<PreparationTicket> getById(@PathVariable Long id) {
        return preparationService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<PreparationTicket> getByOrderId(@PathVariable Long orderId) {
        return preparationService.getByOrderId(orderId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/queue")
    public List<PreparationTicket> getQueue() {
        return preparationService.getActiveQueue();
    }

    @PostMapping
    public ResponseEntity<PreparationTicket> create(@RequestBody PreparationTicket ticket) {
        PreparationTicket created = preparationService.create(ticket);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}/assign")
    public ResponseEntity<PreparationTicket> assignBarista(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        Long baristaId = payload.get("baristaId") != null ? Long.valueOf(payload.get("baristaId").toString()) : null;
        String baristaName = (String) payload.get("baristaName");
        return preparationService.assignBarista(id, baristaId, baristaName)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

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

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (preparationService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
