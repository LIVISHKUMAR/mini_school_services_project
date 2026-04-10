package com.school.attendance.dto;

import com.school.attendance.entity.AttendanceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceResponseDto {
    private Long id;
    private Long studentId;
    private String studentName;
    private String studentEmail;
    private Long courseId;
    private String courseCode;
    private String courseName;
    private LocalDate attendanceDate;
    private AttendanceStatus status;
    private String statusDescription;
    private String remarks;
    private Long markedBy;
    private String markedByName;
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
    private LocalDateTime createdAt;

    public String getStatusDescription() {
        return status != null ? status.getDescription() : null;
    }
}