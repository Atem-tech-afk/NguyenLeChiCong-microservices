package com.example.order_service.repository;

import com.example.order_service.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository thao tác dữ liệu với bảng đơn hàng ({@code orders}).
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    /**
     * Tìm đơn hàng theo mã đơn hàng.
     *
     * @param orderCode mã đơn hàng
     * @return {@link Optional} chứa đơn hàng nếu tồn tại
     */
    Optional<Order> findByOrderCode(String orderCode);

    /**
     * Tìm kiếm đơn hàng theo từ khóa, lọc theo trạng thái và hỗ trợ phân trang.
     *
     * @param keyword từ khóa tìm kiếm (mã đơn, tên hoặc SĐT khách hàng)
     * @param status trạng thái đơn hàng cần lọc
     * @param pageable thông tin phân trang và sắp xếp
     * @return trang kết quả đơn hàng phù hợp
     */
    @Query("""
            SELECT o FROM Order o
            WHERE (:keyword IS NULL OR LOWER(o.orderCode) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(o.customerName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR o.customerPhone LIKE CONCAT('%', :keyword, '%'))
              AND (:status IS NULL OR UPPER(o.status) = UPPER(:status))
            """)
    Page<Order> search(
            @Param("keyword") String keyword,
            @Param("status") String status,
            Pageable pageable
    );
}
