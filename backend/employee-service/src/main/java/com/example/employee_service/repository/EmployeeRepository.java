package com.example.employee_service.repository;

import com.example.employee_service.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository truy vấn dữ liệu nhân viên từ cơ sở dữ liệu.
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    /** Tìm nhân viên theo mã nhân viên. */
    Optional<Employee> findByEmployeeCode(String employeeCode);
    /** Lấy danh sách nhân viên theo vai trò. */
    List<Employee> findByRole(String role);
    /** Lấy danh sách nhân viên theo trạng thái làm việc. */
    List<Employee> findByStatus(String status);
}
