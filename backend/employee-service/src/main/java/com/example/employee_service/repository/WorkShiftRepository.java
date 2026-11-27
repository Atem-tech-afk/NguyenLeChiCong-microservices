package com.example.employee_service.repository;

import com.example.employee_service.entity.WorkShift;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface WorkShiftRepository extends JpaRepository<WorkShift, Long> {
    List<WorkShift> findByEmployeeIdOrderByShiftDateDesc(Long employeeId);
    List<WorkShift> findByShiftDate(LocalDate shiftDate);
}
