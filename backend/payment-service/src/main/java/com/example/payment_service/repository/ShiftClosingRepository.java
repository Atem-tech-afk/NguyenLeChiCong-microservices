package com.example.payment_service.repository;

import com.example.payment_service.entity.ShiftClosing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository JPA truy vấn dữ liệu biên bản chốt ca.
 */
@Repository
public interface ShiftClosingRepository extends JpaRepository<ShiftClosing, Long> {
    /** Lấy danh sách chốt ca theo ngày, sắp xếp mới nhất trước. */
    List<ShiftClosing> findByShiftDateOrderByClosedAtDesc(LocalDate shiftDate);
}
