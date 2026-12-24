package com.example.inventory_service.service;

import com.example.inventory_service.dto.OrderInventoryMessage;
import com.example.inventory_service.entity.Ingredient;
import com.example.inventory_service.entity.InventoryTransaction;
import com.example.inventory_service.repository.IngredientRepository;
import com.example.inventory_service.repository.InventoryTransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service quản lý Kho nguyên liệu, Giao dịch nhập/xuất kho và xử lý message RabbitMQ (inventory-service).
 */
@Service
public class InventoryService {

    private static final Logger log = LoggerFactory.getLogger(InventoryService.class);

    private final IngredientRepository ingredientRepository;
    private final InventoryTransactionRepository transactionRepository;

    public InventoryService(IngredientRepository ingredientRepository,
                            InventoryTransactionRepository transactionRepository) {
        this.ingredientRepository = ingredientRepository;
        this.transactionRepository = transactionRepository;
    }

    /** Lấy toàn bộ danh sách nguyên liệu. */
    public List<Ingredient> getAllIngredients() {
        return ingredientRepository.findAll();
    }

    /** Tìm kiếm nguyên liệu theo tên, lọc nguyên liệu sắp hết hàng (lowStock) và phân trang. */
    public Page<Ingredient> searchIngredients(String keyword, boolean lowStock, Pageable pageable) {
        String normalizedKeyword = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;
        return ingredientRepository.search(normalizedKeyword, lowStock, pageable);
    }

    /** Tìm nguyên liệu theo ID. */
    public Optional<Ingredient> getIngredientById(Long id) {
        return ingredientRepository.findById(id);
    }

    /** Lấy danh sách các nguyên liệu có tồn kho <= ngưỡng cảnh báo. */
    public List<Ingredient> getLowStockIngredients() {
        return ingredientRepository.findLowStockIngredients();
    }

    /** Thêm nguyên liệu mới vào kho. */
    @Transactional
    public Ingredient createIngredient(Ingredient ingredient) {
        ingredient.setId(null);
        return ingredientRepository.save(ingredient);
    }

    /** Cập nhật thông tin nguyên liệu theo ID. */
    @Transactional
    public Optional<Ingredient> updateIngredient(Long id, Ingredient updateData) {
        return ingredientRepository.findById(id).map(existing -> {
            if (updateData.getName() != null) existing.setName(updateData.getName());
            if (updateData.getUnit() != null) existing.setUnit(updateData.getUnit());
            if (updateData.getStockQuantity() != null) existing.setStockQuantity(updateData.getStockQuantity());
            if (updateData.getMinStockAlert() != null) existing.setMinStockAlert(updateData.getMinStockAlert());
            if (updateData.getCostPrice() != null) existing.setCostPrice(updateData.getCostPrice());
            return ingredientRepository.save(existing);
        });
    }

    /** Xóa nguyên liệu theo ID. */
    @Transactional
    public boolean deleteIngredient(Long id) {
        if (ingredientRepository.existsById(id)) {
            ingredientRepository.deleteById(id);
            return true;
        }
        return false;
    }

    /** Nhập thêm số lượng tồn kho và lưu lịch sử giao dịch IMPORT. */
    @Transactional
    public InventoryTransaction importStock(Long ingredientId, BigDecimal quantity, String reason) {
        Ingredient ingredient = ingredientRepository.findById(ingredientId)
                .orElseThrow(() -> new IllegalArgumentException("Ingredient not found with id: " + ingredientId));
        
        ingredient.setStockQuantity(ingredient.getStockQuantity().add(quantity));
        ingredientRepository.save(ingredient);

        InventoryTransaction tx = new InventoryTransaction(
                null,
                ingredient.getId(),
                ingredient.getName(),
                "IMPORT",
                quantity,
                null,
                reason
        );
        return transactionRepository.save(tx);
    }

    /** Xuất kho (trừ tồn kho) và lưu lịch sử giao dịch EXPORT; báo lỗi nếu không đủ hàng. */
    @Transactional
    public InventoryTransaction exportStock(Long ingredientId, BigDecimal quantity, Long orderId, String reason) {
        Ingredient ingredient = ingredientRepository.findById(ingredientId)
                .orElseThrow(() -> new IllegalArgumentException("Ingredient not found with id: " + ingredientId));

        if (ingredient.getStockQuantity().compareTo(quantity) < 0) {
            throw new IllegalStateException("Insufficient stock for " + ingredient.getName());
        }

        ingredient.setStockQuantity(ingredient.getStockQuantity().subtract(quantity));
        ingredientRepository.save(ingredient);

        InventoryTransaction tx = new InventoryTransaction(
                null,
                ingredient.getId(),
                ingredient.getName(),
                "EXPORT",
                quantity,
                orderId,
                reason
        );
        return transactionRepository.save(tx);
    }

    /** Giữ tạm tồn kho cho đơn hàng đang xử lý. */
    @Transactional
    public InventoryTransaction holdStock(Long ingredientId, BigDecimal quantity, Long orderId) {
        return exportStock(ingredientId, quantity, orderId, "Hold stock for order #" + orderId);
    }

    /** Hoàn lại tồn kho khi đơn hàng bị hủy và lưu giao dịch RESTORE. */
    @Transactional
    public InventoryTransaction restoreStock(Long ingredientId, BigDecimal quantity, Long orderId) {
        Ingredient ingredient = ingredientRepository.findById(ingredientId)
                .orElseThrow(() -> new IllegalArgumentException("Ingredient not found with id: " + ingredientId));

        ingredient.setStockQuantity(ingredient.getStockQuantity().add(quantity));
        ingredientRepository.save(ingredient);

        InventoryTransaction tx = new InventoryTransaction(
                null,
                ingredient.getId(),
                ingredient.getName(),
                "RESTORE",
                quantity,
                orderId,
                "Restored stock from cancelled order #" + orderId
        );
        return transactionRepository.save(tx);
    }

    /** Lấy toàn bộ lịch sử giao dịch kho. */
    public List<InventoryTransaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    /** Lấy lịch sử giao dịch theo ID nguyên liệu (mới nhất trước). */
    public List<InventoryTransaction> getTransactionsByIngredient(Long ingredientId) {
        return transactionRepository.findByIngredientIdOrderByCreatedAtDesc(ingredientId);
    }

    /** Lấy lịch sử giao dịch kho liên quan đến một đơn hàng. */
    public List<InventoryTransaction> getTransactionsByOrder(Long orderId) {
        return transactionRepository.findByOrderId(orderId);
    }

    /**
     * Xử lý thông điệp trừ kho bất đồng bộ từ RabbitMQ (order-service gửi sang).
     * Có kiểm tra idempotency theo orderId để tránh trừ kho trùng lặp.
     */
    @Transactional
    public List<InventoryTransaction> processOrderInventory(OrderInventoryMessage message) {
        if (message == null || message.orderId() == null || message.orderId() <= 0) {
            throw new IllegalArgumentException("Thông điệp không hợp lệ: thiếu hoặc sai orderId");
        }
        if (message.items() == null || message.items().isEmpty()) {
            throw new IllegalArgumentException("Thông điệp không hợp lệ: danh sách sản phẩm rỗng (orderId=" + message.orderId() + ")");
        }

        // Idempotency check: tránh xử lý trùng lặp message cho cùng một orderId
        List<InventoryTransaction> existingExports = transactionRepository.findByOrderId(message.orderId()).stream()
                .filter(tx -> "EXPORT".equalsIgnoreCase(tx.getType()))
                .toList();
        if (!existingExports.isEmpty()) {
            log.warn("Bỏ qua message trùng lặp: đơn hàng orderId={} đã được xuất kho trước đó ({} giao dịch).",
                    message.orderId(), existingExports.size());
            return existingExports;
        }

        List<InventoryTransaction> transactions = new ArrayList<>();
        String orderLabel = (message.orderCode() != null && !message.orderCode().isBlank())
                ? message.orderCode()
                : "#" + message.orderId();

        for (OrderInventoryMessage.OrderInventoryItem item : message.items()) {
            if (item == null) {
                throw new IllegalArgumentException("Thông điệp không hợp lệ: phần tử sản phẩm bị null");
            }
            if (item.quantity() == null || item.quantity() <= 0) {
                throw new IllegalArgumentException("Thông điệp không hợp lệ: số lượng phải lớn hơn 0");
            }
            Long targetIngredientId = item.ingredientId() != null ? item.ingredientId() : item.menuItemId();
            if (targetIngredientId == null || targetIngredientId <= 0) {
                throw new IllegalArgumentException("Thông điệp không hợp lệ: thiếu ingredientId/menuItemId hợp lệ");
            }

            String reason = "Xuất kho cho đơn hàng " + orderLabel
                    + (item.itemName() != null && !item.itemName().isBlank() ? " (" + item.itemName() + ")" : "");
            InventoryTransaction tx = exportStock(
                    targetIngredientId,
                    BigDecimal.valueOf(item.quantity()),
                    message.orderId(),
                    reason
            );
            transactions.add(tx);
        }
        return transactions;
    }

    /**
     * Xử lý thông điệp hoàn tồn kho bất đồng bộ từ RabbitMQ khi đơn hàng bị hủy.
     * Có kiểm tra idempotency theo orderId và loại giao dịch RESTORE để tránh hoàn kho trùng lặp.
     */
    @Transactional
    public List<InventoryTransaction> restoreOrderInventory(OrderInventoryMessage message) {
        if (message == null || message.orderId() == null || message.orderId() <= 0) {
            throw new IllegalArgumentException("Thông điệp không hợp lệ: thiếu hoặc sai orderId");
        }
        if (message.items() == null || message.items().isEmpty()) {
            throw new IllegalArgumentException("Thông điệp không hợp lệ: danh sách sản phẩm rỗng (orderId=" + message.orderId() + ")");
        }

        List<InventoryTransaction> existingRestores = transactionRepository.findByOrderId(message.orderId()).stream()
                .filter(tx -> "RESTORE".equalsIgnoreCase(tx.getType()))
                .toList();
        if (!existingRestores.isEmpty()) {
            log.warn("Bỏ qua message trùng lặp: đơn hàng orderId={} đã được hoàn kho trước đó ({} giao dịch).",
                    message.orderId(), existingRestores.size());
            return existingRestores;
        }

        List<InventoryTransaction> transactions = new ArrayList<>();
        for (OrderInventoryMessage.OrderInventoryItem item : message.items()) {
            if (item == null) {
                throw new IllegalArgumentException("Thông điệp không hợp lệ: phần tử sản phẩm bị null");
            }
            if (item.quantity() == null || item.quantity() <= 0) {
                throw new IllegalArgumentException("Thông điệp không hợp lệ: số lượng phải lớn hơn 0");
            }
            Long targetIngredientId = item.ingredientId() != null ? item.ingredientId() : item.menuItemId();
            if (targetIngredientId == null || targetIngredientId <= 0) {
                throw new IllegalArgumentException("Thông điệp không hợp lệ: thiếu ingredientId/menuItemId hợp lệ");
            }

            InventoryTransaction tx = restoreStock(
                    targetIngredientId,
                    BigDecimal.valueOf(item.quantity()),
                    message.orderId()
            );
            transactions.add(tx);
        }
        return transactions;
    }
}
