package com.example.employee_service.controller;

import com.example.employee_service.dto.EmployeeRequest;
import com.example.employee_service.entity.Employee;
import com.example.employee_service.entity.WorkShift;
import com.example.employee_service.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * Controller cung cấp các API REST quản lý nhân viên và lịch ca làm việc.
 */
@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    /** Khởi tạo controller với {@link EmployeeService}. */
    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    /** Lấy danh sách toàn bộ nhân viên. */
    @GetMapping
    public List<Employee> getAll() {
        return employeeService.getAllEmployees();
    }

    /** Lấy thông tin nhân viên theo ID. */
    @GetMapping("/{id}")
    public ResponseEntity<Employee> getById(@PathVariable Long id) {
        return employeeService.getEmployeeById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** Lấy danh sách nhân viên theo vai trò. */
    @GetMapping("/role/{role}")
    public List<Employee> getByRole(@PathVariable String role) {
        return employeeService.getEmployeesByRole(role);
    }

    /** Tạo mới một nhân viên. */
    @PostMapping
    public ResponseEntity<Employee> create(@Valid @RequestBody EmployeeRequest request) {
        Employee employee = new Employee(
                null,
                request.employeeCode(),
                request.fullName(),
                request.phoneNumber(),
                request.email(),
                request.role(),
                request.status(),
                request.hourlySalary(),
                request.joinedDate()
        );
        Employee created = employeeService.createEmployee(employee);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /** Cập nhật thông tin nhân viên theo ID. */
    @PutMapping("/{id}")
    public ResponseEntity<Employee> update(@PathVariable Long id, @Valid @RequestBody EmployeeRequest request) {
        Employee employee = new Employee(
                id,
                request.employeeCode(),
                request.fullName(),
                request.phoneNumber(),
                request.email(),
                request.role(),
                request.status(),
                request.hourlySalary(),
                request.joinedDate()
        );
        return employeeService.updateEmployee(id, employee)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** Cập nhật trạng thái làm việc của nhân viên theo ID. */
    @RequestMapping(value = "/{id}/status", method = {RequestMethod.PATCH, RequestMethod.PUT})
    public ResponseEntity<Employee> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        String status = payload.get("status");
        if (status == null || status.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        return employeeService.updateStatus(id, status)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** Xóa nhân viên theo ID. */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (employeeService.deleteEmployee(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // --- WorkShift endpoints ---
    /** Lấy danh sách toàn bộ ca làm việc. */
    @GetMapping("/shifts")
    public List<WorkShift> getAllShifts() {
        return employeeService.getAllWorkShifts();
    }

    /** Lấy danh sách ca làm việc của một nhân viên theo ID. */
    @GetMapping("/shifts/employee/{employeeId}")
    public List<WorkShift> getShiftsByEmployee(@PathVariable Long employeeId) {
        return employeeService.getShiftsByEmployee(employeeId);
    }

    /** Lấy danh sách ca làm việc theo ngày. */
    @GetMapping("/shifts/date/{date}")
    public List<WorkShift> getShiftsByDate(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return employeeService.getShiftsByDate(date);
    }

    /** Xếp ca làm việc mới cho nhân viên. */
    @PostMapping("/shifts")
    public ResponseEntity<WorkShift> scheduleShift(@RequestBody WorkShift shift) {
        WorkShift scheduled = employeeService.scheduleShift(shift);
        return ResponseEntity.status(HttpStatus.CREATED).body(scheduled);
    }

    /** Cập nhật trạng thái ca làm việc theo ID. */
    @RequestMapping(value = "/shifts/{shiftId}/status", method = {RequestMethod.PATCH, RequestMethod.PUT})
    public ResponseEntity<WorkShift> updateShiftStatus(@PathVariable Long shiftId, @RequestBody Map<String, String> payload) {
        String status = payload.get("status");
        if (status == null || status.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        return employeeService.updateShiftStatus(shiftId, status)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** Xóa ca làm việc theo ID. */
    @DeleteMapping("/shifts/{shiftId}")
    public ResponseEntity<Void> deleteShift(@PathVariable Long shiftId) {
        if (employeeService.deleteShift(shiftId)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
