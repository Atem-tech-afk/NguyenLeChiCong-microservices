package com.example.employee_service.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "work_shifts")
public class WorkShift {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long employeeId;

    @Column(length = 100)
    private String employeeName;

    @Column(nullable = false)
    private LocalDate shiftDate;

    @Column(nullable = false, length = 30)
    private String shiftType; // MORNING (6:30 - 12:00), AFTERNOON (12:00 - 17:30), EVENING (17:30 - 23:00)

    @Column(nullable = false, length = 30)
    private String status = "SCHEDULED"; // SCHEDULED, PRESENT, ABSENT

    @Column(length = 255)
    private String note;

    public WorkShift() {
        this.shiftDate = LocalDate.now();
    }

    public WorkShift(Long id, Long employeeId, String employeeName, LocalDate shiftDate, String shiftType, String status, String note) {
        this.id = id;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.shiftDate = shiftDate != null ? shiftDate : LocalDate.now();
        this.shiftType = shiftType;
        this.status = status != null ? status : "SCHEDULED";
        this.note = note;
    }

    @PrePersist
    public void prePersist() {
        if (this.shiftDate == null) {
            this.shiftDate = LocalDate.now();
        }
        if (this.status == null || this.status.isBlank()) {
            this.status = "SCHEDULED";
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public LocalDate getShiftDate() {
        return shiftDate;
    }

    public void setShiftDate(LocalDate shiftDate) {
        this.shiftDate = shiftDate;
    }

    public String getShiftType() {
        return shiftType;
    }

    public void setShiftType(String shiftType) {
        this.shiftType = shiftType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
