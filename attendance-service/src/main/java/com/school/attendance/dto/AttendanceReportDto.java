package com.school.attendance.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttendanceReportDto {
    private Long studentId;
    private String studentName;
    private String studentEmail;
    private Long courseId;
    private String courseName;
    private Integer totalClasses;
    private Integer presentCount;
    private Integer absentCount;
    private Integer lateCount;
    private Double attendancePercentage;
    private String status; // Good, Average, Poor

    public Double getAttendancePercentage() {
        if (totalClasses == null || totalClasses == 0) return 0.0;
        return (presentCount != null ? presentCount * 100.0 / totalClasses : 0.0);
    }

    public String getStatus() {
        Double percentage = getAttendancePercentage();
        if (percentage >= 75) return "Good";
        if (percentage >= 60) return "Average";
        return "Poor";
    }
}