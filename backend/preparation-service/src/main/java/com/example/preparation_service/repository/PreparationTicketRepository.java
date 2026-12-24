package com.example.preparation_service.repository;

import com.example.preparation_service.entity.PreparationTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository JPA truy vấn dữ liệu phiếu pha chế.
 */
@Repository
public interface PreparationTicketRepository extends JpaRepository<PreparationTicket, Long> {
    /** Lấy danh sách phiếu theo tập trạng thái, sắp xếp tăng dần theo thời gian nhận. */
    List<PreparationTicket> findByStatusInOrderByReceivedTimeAsc(List<String> statuses);
    /** Tìm phiếu pha chế theo ID đơn hàng. */
    Optional<PreparationTicket> findByOrderId(Long orderId);
    /** Lấy danh sách phiếu pha chế được giao cho một Barista. */
    List<PreparationTicket> findByBaristaId(Long baristaId);
}
