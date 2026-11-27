package com.example.payment_service.repository;

import com.example.payment_service.entity.ShiftClosing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ShiftClosingRepository extends JpaRepository<ShiftClosing, Long> {
    List<ShiftClosing> findByShiftDateOrderByClosedAtDesc(LocalDate shiftDate);
}
