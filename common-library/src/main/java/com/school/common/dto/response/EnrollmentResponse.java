package com.school.common.dto.response;

import lombok.Data;
import com.school.common.dto.enums.EnrollmentStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class EnrollmentResponse {
    private Long id;
    private Long studentId;
    private String studentName;
    private Long courseId;
    private String courseName;
    private String courseCode;
    private LocalDate enrollmentDate;
    private EnrollmentStatus status;
    private LocalDateTime createdAt;
}