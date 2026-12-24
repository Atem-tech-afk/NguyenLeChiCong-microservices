package com.example.employee_service.repository;

import com.example.employee_service.entity.WorkShift;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository truy vấn dữ liệu ca làm việc từ cơ sở dữ liệu.
 */
@Repository
public interface WorkShiftRepository extends JpaRepository<WorkShift, Long> {
    /** Lấy danh sách ca làm việc của một nhân viên, sắp xếp theo ngày giảm dần. */
    List<WorkShift> findByEmployeeIdOrderByShiftDateDesc(Long employeeId);
    /** Lấy danh sách ca làm việc theo ngày. */
    List<WorkShift> findByShiftDate(LocalDate shiftDate);
}
