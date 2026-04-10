package com.school.attendance.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "attendances",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_attendance_student_course_date",
                        columnNames = {"student_id", "course_id", "attendance_date"})
        },
        indexes = {
                @Index(name = "idx_attendance_student", columnList = "student_id"),
                @Index(name = "idx_attendance_course", columnList = "course_id"),
                @Index(name = "idx_attendance_date", columnList = "attendance_date"),
                @Index(name = "idx_attendance_status", columnList = "status"),
                @Index(name = "idx_attendance_student_course", columnList = "student_id, course_id")
        })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    @NotNull(message = "Student ID is required")
    private Long studentId;

    @Column(name = "course_id", nullable = false)
    @NotNull(message = "Course ID is required")
    private Long courseId;

    @Column(name = "attendance_date", nullable = false)
    @NotNull(message = "Attendance date is required")
    private LocalDate attendanceDate;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private AttendanceStatus status;

    @Column(name = "marked_by")
    private Long markedBy;

    @Column(name = "remarks", length = 500)
    private String remarks;

    @Column(name = "check_in_time")
    private LocalDateTime checkInTime;

    @Column(name = "check_out_time")
    private LocalDateTime checkOutTime;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (attendanceDate == null) {
            attendanceDate = LocalDate.now();
        }
        if (checkInTime == null && status == AttendanceStatus.PRESENT) {
            checkInTime = LocalDateTime.now();
        }
    }

    // Business methods
    public boolean isPresent() {
        return status == AttendanceStatus.PRESENT;
    }

    public boolean isAbsent() {
        return status == AttendanceStatus.ABSENT;
    }

    public boolean isLate() {
        return status == AttendanceStatus.LATE;
    }
}