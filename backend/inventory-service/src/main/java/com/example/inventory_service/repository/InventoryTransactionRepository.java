package com.example.inventory_service.repository;

import com.example.inventory_service.entity.InventoryTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository truy vấn lịch sử giao dịch nhập/xuất/giữ/hoàn kho.
 */
@Repository
public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long> {
    /** Lấy danh sách giao dịch của một nguyên liệu, sắp xếp mới nhất trước. */
    List<InventoryTransaction> findByIngredientIdOrderByCreatedAtDesc(Long ingredientId);
    /** Lấy danh sách giao dịch liên quan đến một đơn hàng. */
    List<InventoryTransaction> findByOrderId(Long orderId);
}
