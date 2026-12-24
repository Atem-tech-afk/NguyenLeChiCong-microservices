package com.example.inventory_service.controller;

import com.example.inventory_service.dto.IngredientRequest;
import com.example.inventory_service.entity.Ingredient;
import com.example.inventory_service.entity.InventoryTransaction;
import com.example.inventory_service.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Controller cung cấp REST API quản lý nguyên liệu, nhập/xuất/giữ/hoàn kho và lịch sử giao dịch.
 */
@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    // --- Ingredients endpoints ---
    /** Lấy toàn bộ danh sách nguyên liệu. */
    @GetMapping("/ingredients")
    public List<Ingredient> getAllIngredients() {
        return inventoryService.getAllIngredients();
    }

    /** Tìm kiếm nguyên liệu theo từ khóa, trạng thái sắp hết hàng và phân trang. */
    @GetMapping("/ingredients/search")
    public Page<Ingredient> searchIngredients(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "false") boolean lowStock,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir
    ) {
        Sort sort = "desc".equalsIgnoreCase(sortDir)
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();
        return inventoryService.searchIngredients(keyword, lowStock, PageRequest.of(page, size, sort));
    }

    /** Lấy thông tin chi tiết nguyên liệu theo ID. */
    @GetMapping("/ingredients/{id}")
    public ResponseEntity<Ingredient> getIngredientById(@PathVariable Long id) {
        return inventoryService.getIngredientById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** Lấy danh sách các nguyên liệu có tồn kho dưới hoặc bằng ngưỡng cảnh báo. */
    @GetMapping("/ingredients/low-stock")
    public List<Ingredient> getLowStockIngredients() {
        return inventoryService.getLowStockIngredients();
    }

    /** Tạo mới một nguyên liệu trong kho. */
    @PostMapping("/ingredients")
    public ResponseEntity<Ingredient> createIngredient(@Valid @RequestBody IngredientRequest request) {
        Ingredient ingredient = new Ingredient(
                null,
                request.name(),
                request.unit(),
                request.stockQuantity(),
                request.minStockAlert(),
                request.costPrice()
        );
        Ingredient created = inventoryService.createIngredient(ingredient);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /** Cập nhật thông tin nguyên liệu theo ID. */
    @PutMapping("/ingredients/{id}")
    public ResponseEntity<Ingredient> updateIngredient(@PathVariable Long id, @Valid @RequestBody IngredientRequest request) {
        Ingredient ingredient = new Ingredient(
                id,
                request.name(),
                request.unit(),
                request.stockQuantity(),
                request.minStockAlert(),
                request.costPrice()
        );
        return inventoryService.updateIngredient(id, ingredient)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** Xóa nguyên liệu theo ID. */
    @DeleteMapping("/ingredients/{id}")
    public ResponseEntity<Void> deleteIngredient(@PathVariable Long id) {
        if (inventoryService.deleteIngredient(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // --- Stock operations ---
    /** Nhập thêm số lượng nguyên liệu vào kho. */
    @PostMapping("/import")
    public ResponseEntity<InventoryTransaction> importStock(@RequestBody Map<String, Object> payload) {
        Long ingredientId = Long.valueOf(payload.get("ingredientId").toString());
        BigDecimal quantity = new BigDecimal(payload.get("quantity").toString());
        String reason = (String) payload.getOrDefault("reason", "Stock import");
        InventoryTransaction tx = inventoryService.importStock(ingredientId, quantity, reason);
        return ResponseEntity.ok(tx);
    }

    /** Xuất nguyên liệu ra khỏi kho. */
    @PostMapping("/export")
    public ResponseEntity<InventoryTransaction> exportStock(@RequestBody Map<String, Object> payload) {
        Long ingredientId = Long.valueOf(payload.get("ingredientId").toString());
        BigDecimal quantity = new BigDecimal(payload.get("quantity").toString());
        Long orderId = payload.get("orderId") != null ? Long.valueOf(payload.get("orderId").toString()) : null;
        String reason = (String) payload.getOrDefault("reason", "Stock export");
        InventoryTransaction tx = inventoryService.exportStock(ingredientId, quantity, orderId, reason);
        return ResponseEntity.ok(tx);
    }

    /** Giữ tạm tồn kho nguyên liệu cho một đơn hàng. */
    @PostMapping("/hold")
    public ResponseEntity<InventoryTransaction> holdStock(@RequestBody Map<String, Object> payload) {
        Long ingredientId = Long.valueOf(payload.get("ingredientId").toString());
        BigDecimal quantity = new BigDecimal(payload.get("quantity").toString());
        Long orderId = Long.valueOf(payload.get("orderId").toString());
        InventoryTransaction tx = inventoryService.holdStock(ingredientId, quantity, orderId);
        return ResponseEntity.ok(tx);
    }

    /** Hoàn lại tồn kho nguyên liệu khi hủy hoặc điều chỉnh đơn hàng. */
    @PostMapping("/restore")
    public ResponseEntity<InventoryTransaction> restoreStock(@RequestBody Map<String, Object> payload) {
        Long ingredientId = Long.valueOf(payload.get("ingredientId").toString());
        BigDecimal quantity = new BigDecimal(payload.get("quantity").toString());
        Long orderId = Long.valueOf(payload.get("orderId").toString());
        InventoryTransaction tx = inventoryService.restoreStock(ingredientId, quantity, orderId);
        return ResponseEntity.ok(tx);
    }

    // --- Transactions history ---
    /** Lấy toàn bộ lịch sử giao dịch kho. */
    @GetMapping("/transactions")
    public List<InventoryTransaction> getAllTransactions() {
        return inventoryService.getAllTransactions();
    }

    /** Lấy lịch sử giao dịch kho theo ID nguyên liệu. */
    @GetMapping("/transactions/ingredient/{ingredientId}")
    public List<InventoryTransaction> getTransactionsByIngredient(@PathVariable Long ingredientId) {
        return inventoryService.getTransactionsByIngredient(ingredientId);
    }

    /** Lấy lịch sử giao dịch kho theo ID đơn hàng. */
    @GetMapping("/transactions/order/{orderId}")
    public List<InventoryTransaction> getTransactionsByOrder(@PathVariable Long orderId) {
        return inventoryService.getTransactionsByOrder(orderId);
    }
}
