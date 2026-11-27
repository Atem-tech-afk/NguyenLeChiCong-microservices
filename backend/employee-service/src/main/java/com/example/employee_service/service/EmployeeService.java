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

@Service
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final WorkShiftRepository workShiftRepository;

    public EmployeeService(EmployeeRepository employeeRepository, WorkShiftRepository workShiftRepository) {
        this.employeeRepository = employeeRepository;
        this.workShiftRepository = workShiftRepository;
    }

    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    public Optional<Employee> getEmployeeById(Long id) {
        return employeeRepository.findById(id);
    }

    public List<Employee> getEmployeesByRole(String role) {
        return employeeRepository.findByRole(role);
    }

    @Transactional
    public Employee createEmployee(Employee employee) {
        employee.setId(null);
        return employeeRepository.save(employee);
    }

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

    @Transactional
    public Optional<Employee> updateStatus(Long id, String status) {
        return employeeRepository.findById(id).map(existing -> {
            existing.setStatus(status);
            return employeeRepository.save(existing);
        });
    }

    @Transactional
    public boolean deleteEmployee(Long id) {
        if (employeeRepository.existsById(id)) {
            employeeRepository.deleteById(id);
            return true;
        }
        return false;
    }

    // --- WorkShift logic ---
    public List<WorkShift> getAllWorkShifts() {
        return workShiftRepository.findAll();
    }

    public List<WorkShift> getShiftsByEmployee(Long employeeId) {
        return workShiftRepository.findByEmployeeIdOrderByShiftDateDesc(employeeId);
    }

    public List<WorkShift> getShiftsByDate(LocalDate date) {
        return workShiftRepository.findByShiftDate(date);
    }

    @Transactional
    public WorkShift scheduleShift(WorkShift shift) {
        shift.setId(null);
        return workShiftRepository.save(shift);
    }

    @Transactional
    public Optional<WorkShift> updateShiftStatus(Long shiftId, String status) {
        return workShiftRepository.findById(shiftId).map(shift -> {
            shift.setStatus(status);
            return workShiftRepository.save(shift);
        });
    }

    @Transactional
    public boolean deleteShift(Long shiftId) {
        if (workShiftRepository.existsById(shiftId)) {
            workShiftRepository.deleteById(shiftId);
            return true;
        }
        return false;
    }
}
