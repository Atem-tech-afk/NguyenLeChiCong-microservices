package com.example.employee_service.controller;

import com.example.employee_service.entity.Employee;
import com.example.employee_service.entity.WorkShift;
import com.example.employee_service.service.EmployeeService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
@CrossOrigin(origins = "*")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public List<Employee> getAll() {
        return employeeService.getAllEmployees();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Employee> getById(@PathVariable Long id) {
        return employeeService.getEmployeeById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/role/{role}")
    public List<Employee> getByRole(@PathVariable String role) {
        return employeeService.getEmployeesByRole(role);
    }

    @PostMapping
    public ResponseEntity<Employee> create(@RequestBody Employee employee) {
        Employee created = employeeService.createEmployee(employee);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Employee> update(@PathVariable Long id, @RequestBody Employee employee) {
        return employeeService.updateEmployee(id, employee)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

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

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (employeeService.deleteEmployee(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    // --- WorkShift endpoints ---
    @GetMapping("/shifts")
    public List<WorkShift> getAllShifts() {
        return employeeService.getAllWorkShifts();
    }

    @GetMapping("/shifts/employee/{employeeId}")
    public List<WorkShift> getShiftsByEmployee(@PathVariable Long employeeId) {
        return employeeService.getShiftsByEmployee(employeeId);
    }

    @GetMapping("/shifts/date/{date}")
    public List<WorkShift> getShiftsByDate(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return employeeService.getShiftsByDate(date);
    }

    @PostMapping("/shifts")
    public ResponseEntity<WorkShift> scheduleShift(@RequestBody WorkShift shift) {
        WorkShift scheduled = employeeService.scheduleShift(shift);
        return ResponseEntity.status(HttpStatus.CREATED).body(scheduled);
    }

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

    @DeleteMapping("/shifts/{shiftId}")
    public ResponseEntity<Void> deleteShift(@PathVariable Long shiftId) {
        if (employeeService.deleteShift(shiftId)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
