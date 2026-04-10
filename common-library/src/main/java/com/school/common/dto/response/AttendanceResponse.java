package com.school.common.dto.response;

import lombok.Data;
import com.school.common.dto.enums.AttendanceStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class AttendanceResponse {
    private Long id;
    private Long studentId;
    private String studentName;
    private Long courseId;
    private String courseName;
    private LocalDate attendanceDate;
    private AttendanceStatus status;
    private String remarks;
    private Long markedBy;
    private LocalDateTime createdAt;
}