package com.example.order_service.repository;

import com.example.order_service.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository thao tác dữ liệu với bảng chi tiết đơn hàng ({@code order_items}).
 */
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    /**
     * Tìm danh sách chi tiết món thuộc một đơn hàng theo ID đơn hàng.
     *
     * @param orderId mã định danh đơn hàng
     * @return danh sách chi tiết món của đơn hàng
     */
    List<OrderItem> findByOrderId(Long orderId);
}
