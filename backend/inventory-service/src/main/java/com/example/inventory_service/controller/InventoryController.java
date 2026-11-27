package com.example.inventory_service.controller;

import com.example.inventory_service.entity.Ingredient;
import com.example.inventory_service.entity.InventoryTransaction;
import com.example.inventory_service.service.InventoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
@CrossOrigin(origins = "*")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    // --- Ingredients endpoints ---
    @GetMapping("/ingredients")
    public List<Ingredient> getAllIngredients() {
        return inventoryService.getAllIngredients();
    }

    @GetMapping("/ingredients/{id}")
    public ResponseEntity<Ingredient> getIngredientById(@PathVariable Long id) {
        return inventoryService.getIngredientById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/ingredients/low-stock")
    public List<Ingredient> getLowStockIngredients() {
        return inventoryService.getLowStockIngredients();
    }

    @PostMapping("/ingredients")
    public ResponseEntity<Ingredient> createIngredient(@RequestBody Ingredient ingredient) {
        Ingredient created = inventoryService.createIngredient(ingredient);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/ingredients/{id}")
    public ResponseEntity<Ingredient> updateIngredient(@PathVariable Long id, @RequestBody Ingredient ingredient) {
        return inventoryService.updateIngredient(id, ingredient)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/ingredients/{id}")
    public ResponseEntity<Void> deleteIngredient(@PathVariable Long id) {
        if (inventoryService.deleteIngredient(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // --- Stock operations ---
    @PostMapping("/import")
    public ResponseEntity<InventoryTransaction> importStock(@RequestBody Map<String, Object> payload) {
        Long ingredientId = Long.valueOf(payload.get("ingredientId").toString());
        BigDecimal quantity = new BigDecimal(payload.get("quantity").toString());
        String reason = (String) payload.getOrDefault("reason", "Stock import");
        InventoryTransaction tx = inventoryService.importStock(ingredientId, quantity, reason);
        return ResponseEntity.ok(tx);
    }

    @PostMapping("/export")
    public ResponseEntity<InventoryTransaction> exportStock(@RequestBody Map<String, Object> payload) {
        Long ingredientId = Long.valueOf(payload.get("ingredientId").toString());
        BigDecimal quantity = new BigDecimal(payload.get("quantity").toString());
        Long orderId = payload.get("orderId") != null ? Long.valueOf(payload.get("orderId").toString()) : null;
        String reason = (String) payload.getOrDefault("reason", "Stock export");
        InventoryTransaction tx = inventoryService.exportStock(ingredientId, quantity, orderId, reason);
        return ResponseEntity.ok(tx);
    }

    @PostMapping("/hold")
    public ResponseEntity<InventoryTransaction> holdStock(@RequestBody Map<String, Object> payload) {
        Long ingredientId = Long.valueOf(payload.get("ingredientId").toString());
        BigDecimal quantity = new BigDecimal(payload.get("quantity").toString());
        Long orderId = Long.valueOf(payload.get("orderId").toString());
        InventoryTransaction tx = inventoryService.holdStock(ingredientId, quantity, orderId);
        return ResponseEntity.ok(tx);
    }

    @PostMapping("/restore")
    public ResponseEntity<InventoryTransaction> restoreStock(@RequestBody Map<String, Object> payload) {
        Long ingredientId = Long.valueOf(payload.get("ingredientId").toString());
        BigDecimal quantity = new BigDecimal(payload.get("quantity").toString());
        Long orderId = Long.valueOf(payload.get("orderId").toString());
        InventoryTransaction tx = inventoryService.restoreStock(ingredientId, quantity, orderId);
        return ResponseEntity.ok(tx);
    }

    // --- Transactions history ---
    @GetMapping("/transactions")
    public List<InventoryTransaction> getAllTransactions() {
        return inventoryService.getAllTransactions();
    }

    @GetMapping("/transactions/ingredient/{ingredientId}")
    public List<InventoryTransaction> getTransactionsByIngredient(@PathVariable Long ingredientId) {
        return inventoryService.getTransactionsByIngredient(ingredientId);
    }

    @GetMapping("/transactions/order/{orderId}")
    public List<InventoryTransaction> getTransactionsByOrder(@PathVariable Long orderId) {
        return inventoryService.getTransactionsByOrder(orderId);
    }
}
