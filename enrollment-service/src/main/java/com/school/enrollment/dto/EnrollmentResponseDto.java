package com.school.enrollment.dto;

import com.school.enrollment.entity.EnrollmentStatus;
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
public class EnrollmentResponseDto {
    private Long id;
    private Long studentId;
    private String studentName;
    private String studentEmail;
    private Long courseId;
    private String courseCode;
    private String courseName;
    private Integer credits;
    private LocalDate enrollmentDate;
    private EnrollmentStatus status;
    private LocalDate dropDate;
    private String grade;
    private Double gradePoints;
    private String remarks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}