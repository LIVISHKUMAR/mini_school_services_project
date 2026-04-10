package com.school.common.dto.request;

import lombok.Data;
import com.school.common.dto.enums.AttendanceStatus;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
public class AttendanceRequest {

    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotNull(message = "Course ID is required")
    private Long courseId;

    @NotNull(message = "Attendance date is required")
    private LocalDate attendanceDate;

    @NotNull(message = "Attendance status is required")
    private AttendanceStatus status;

    private String remarks;
}