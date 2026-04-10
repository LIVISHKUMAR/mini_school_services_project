package com.school.course.dto;

import com.school.course.entity.CourseStatus;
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
public class CourseResponseDto {
    private Long id;
    private String courseCode;
    private String courseName;
    private String description;
    private Integer credits;
    private String department;
    private String instructor;
    private Integer maxCapacity;
    private Integer currentEnrollment;
    private Integer availableSeats;
    private Boolean isAvailable;
    private LocalDate startDate;
    private LocalDate endDate;
    private String schedule;
    private String room;
    private CourseStatus status;
    private String prerequisites;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Calculated field
    public Integer getAvailableSeats() {
        if (maxCapacity != null && currentEnrollment != null) {
            return maxCapacity - currentEnrollment;
        }
        return null;
    }

    public Boolean getIsAvailable() {
        return isActive && status == CourseStatus.ACTIVE && getAvailableSeats() > 0;
    }
}