package com.example.inventory_service.repository;

import com.example.inventory_service.entity.InventoryTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long> {
    List<InventoryTransaction> findByIngredientIdOrderByCreatedAtDesc(Long ingredientId);
    List<InventoryTransaction> findByOrderId(Long orderId);
}
