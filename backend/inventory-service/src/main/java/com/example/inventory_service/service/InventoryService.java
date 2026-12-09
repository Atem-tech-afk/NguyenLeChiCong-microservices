package com.example.inventory_service.service;

import com.example.inventory_service.dto.OrderInventoryMessage;
import com.example.inventory_service.entity.Ingredient;
import com.example.inventory_service.entity.InventoryTransaction;
import com.example.inventory_service.repository.IngredientRepository;
import com.example.inventory_service.repository.InventoryTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class InventoryService {

    private final IngredientRepository ingredientRepository;
    private final InventoryTransactionRepository transactionRepository;

    public InventoryService(IngredientRepository ingredientRepository,
                            InventoryTransactionRepository transactionRepository) {
        this.ingredientRepository = ingredientRepository;
        this.transactionRepository = transactionRepository;
    }

    public List<Ingredient> getAllIngredients() {
        return ingredientRepository.findAll();
    }

    public Optional<Ingredient> getIngredientById(Long id) {
        return ingredientRepository.findById(id);
    }

    public List<Ingredient> getLowStockIngredients() {
        return ingredientRepository.findLowStockIngredients();
    }

    @Transactional
    public Ingredient createIngredient(Ingredient ingredient) {
        ingredient.setId(null);
        return ingredientRepository.save(ingredient);
    }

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

    @Transactional
    public boolean deleteIngredient(Long id) {
        if (ingredientRepository.existsById(id)) {
            ingredientRepository.deleteById(id);
            return true;
        }
        return false;
    }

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

    @Transactional
    public InventoryTransaction holdStock(Long ingredientId, BigDecimal quantity, Long orderId) {
        return exportStock(ingredientId, quantity, orderId, "Hold stock for order #" + orderId);
    }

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

    public List<InventoryTransaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public List<InventoryTransaction> getTransactionsByIngredient(Long ingredientId) {
        return transactionRepository.findByIngredientIdOrderByCreatedAtDesc(ingredientId);
    }

    public List<InventoryTransaction> getTransactionsByOrder(Long orderId) {
        return transactionRepository.findByOrderId(orderId);
    }

    @Transactional
    public List<InventoryTransaction> processOrderInventory(OrderInventoryMessage message) {
        if (message == null || message.orderId() == null || message.orderId() <= 0) {
            throw new IllegalArgumentException("Thông điệp không hợp lệ: thiếu hoặc sai orderId");
        }
        if (message.items() == null || message.items().isEmpty()) {
            throw new IllegalArgumentException("Thông điệp không hợp lệ: danh sách sản phẩm rỗng (orderId=" + message.orderId() + ")");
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
}
