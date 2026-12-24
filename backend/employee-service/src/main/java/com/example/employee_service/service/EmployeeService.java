package com.example.employee_service.service;

import com.example.employee_service.entity.Employee;
import com.example.employee_service.entity.WorkShift;
import com.example.employee_service.repository.EmployeeRepository;
import com.example.employee_service.repository.WorkShiftRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service quản lý Nhân viên và Lịch ca làm việc (employee-service).
 */
@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final WorkShiftRepository workShiftRepository;

    public EmployeeService(EmployeeRepository employeeRepository, WorkShiftRepository workShiftRepository) {
        this.employeeRepository = employeeRepository;
        this.workShiftRepository = workShiftRepository;
    }

    /** Lấy danh sách toàn bộ nhân viên. */
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    /** Tìm nhân viên theo ID. */
    public Optional<Employee> getEmployeeById(Long id) {
        return employeeRepository.findById(id);
    }

    /** Lọc nhân viên theo vai trò (MANAGER, CASHIER, BARISTA, STAFF). */
    public List<Employee> getEmployeesByRole(String role) {
        return employeeRepository.findByRole(role);
    }

    /** Thêm nhân viên mới. */
    @Transactional
    public Employee createEmployee(Employee employee) {
        employee.setId(null);
        return employeeRepository.save(employee);
    }

    /** Cập nhật thông tin nhân viên theo ID. */
    @Transactional
    public Optional<Employee> updateEmployee(Long id, Employee updateData) {
        return employeeRepository.findById(id).map(existing -> {
            if (updateData.getFullName() != null) existing.setFullName(updateData.getFullName());
            if (updateData.getPhoneNumber() != null) existing.setPhoneNumber(updateData.getPhoneNumber());
            if (updateData.getEmail() != null) existing.setEmail(updateData.getEmail());
            if (updateData.getRole() != null) existing.setRole(updateData.getRole());
            if (updateData.getHourlySalary() != null) existing.setHourlySalary(updateData.getHourlySalary());
            return employeeRepository.save(existing);
        });
    }

    /** Cập nhật trạng thái làm việc của nhân viên (ACTIVE / INACTIVE). */
    @Transactional
    public Optional<Employee> updateStatus(Long id, String status) {
        return employeeRepository.findById(id).map(existing -> {
            existing.setStatus(status);
            return employeeRepository.save(existing);
        });
    }

    /** Xóa nhân viên theo ID. */
    @Transactional
    public boolean deleteEmployee(Long id) {
        if (employeeRepository.existsById(id)) {
            employeeRepository.deleteById(id);
            return true;
        }
        return false;
    }

    // --- Nghiệp vụ Ca làm việc (WorkShift) ---

    /** Lấy toàn bộ danh sách ca làm việc. */
    public List<WorkShift> getAllWorkShifts() {
        return workShiftRepository.findAll();
    }

    /** Lấy danh sách ca làm việc của một nhân viên (mới nhất trước). */
    public List<WorkShift> getShiftsByEmployee(Long employeeId) {
        return workShiftRepository.findByEmployeeIdOrderByShiftDateDesc(employeeId);
    }

    /** Lấy danh sách ca làm việc theo ngày. */
    public List<WorkShift> getShiftsByDate(LocalDate date) {
        return workShiftRepository.findByShiftDate(date);
    }

    /** Xếp ca làm việc mới cho nhân viên. */
    @Transactional
    public WorkShift scheduleShift(WorkShift shift) {
        shift.setId(null);
        return workShiftRepository.save(shift);
    }

    /** Cập nhật trạng thái ca làm (SCHEDULED, PRESENT, ABSENT). */
    @Transactional
    public Optional<WorkShift> updateShiftStatus(Long shiftId, String status) {
        return workShiftRepository.findById(shiftId).map(shift -> {
            shift.setStatus(status);
            return workShiftRepository.save(shift);
        });
    }

    /** Xóa ca làm việc theo ID. */
    @Transactional
    public boolean deleteShift(Long shiftId) {
        if (workShiftRepository.existsById(shiftId)) {
            workShiftRepository.deleteById(shiftId);
            return true;
        }
        return false;
    }
}
