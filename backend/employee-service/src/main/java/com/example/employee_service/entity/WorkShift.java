package com.example.employee_service.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * Thực thể đại diện cho ca làm việc của nhân viên.
 */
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

    /** Khởi tạo ca làm việc mặc định với ngày hiện tại. */
    public WorkShift() {
        this.shiftDate = LocalDate.now();
    }

    /** Khởi tạo ca làm việc với đầy đủ thông tin. */
    public WorkShift(Long id, Long employeeId, String employeeName, LocalDate shiftDate, String shiftType, String status, String note) {
        this.id = id;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.shiftDate = shiftDate != null ? shiftDate : LocalDate.now();
        this.shiftType = shiftType;
        this.status = status != null ? status : "SCHEDULED";
        this.note = note;
    }

    /** Thiết lập giá trị mặc định trước khi lưu ca làm việc vào cơ sở dữ liệu. */
    @PrePersist
    public void prePersist() {
        if (this.shiftDate == null) {
            this.shiftDate = LocalDate.now();
        }
        if (this.status == null || this.status.isBlank()) {
            this.status = "SCHEDULED";
        }
    }

    /** Lấy ID ca làm việc. */
    public Long getId() {
        return id;
    }

    /** Gán ID ca làm việc. */
    public void setId(Long id) {
        this.id = id;
    }

    /** Lấy ID nhân viên phụ trách ca làm. */
    public Long getEmployeeId() {
        return employeeId;
    }

    /** Gán ID nhân viên phụ trách ca làm. */
    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    /** Lấy tên nhân viên phụ trách ca làm. */
    public String getEmployeeName() {
        return employeeName;
    }

    /** Gán tên nhân viên phụ trách ca làm. */
    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    /** Lấy ngày của ca làm việc. */
    public LocalDate getShiftDate() {
        return shiftDate;
    }

    /** Gán ngày của ca làm việc. */
    public void setShiftDate(LocalDate shiftDate) {
        this.shiftDate = shiftDate;
    }

    /** Lấy loại ca làm việc (MORNING, AFTERNOON, EVENING). */
    public String getShiftType() {
        return shiftType;
    }

    /** Gán loại ca làm việc (MORNING, AFTERNOON, EVENING). */
    public void setShiftType(String shiftType) {
        this.shiftType = shiftType;
    }

    /** Lấy trạng thái ca làm việc. */
    public String getStatus() {
        return status;
    }

    /** Gán trạng thái ca làm việc. */
    public void setStatus(String status) {
        this.status = status;
    }

    /** Lấy ghi chú của ca làm việc. */
    public String getNote() {
        return note;
    }

    /** Gán ghi chú cho ca làm việc. */
    public void setNote(String note) {
        this.note = note;
    }
}
