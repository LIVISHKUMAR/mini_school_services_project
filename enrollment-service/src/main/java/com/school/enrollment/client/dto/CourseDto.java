package com.school.enrollment.client.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseDto {
    private Long id;
    private String courseCode;
    private String courseName;
    private Integer credits;
    private Integer maxCapacity;
    private Integer currentEnrollment;
    private Integer availableSeats;
    private Boolean isAvailable;
    private String status;
}