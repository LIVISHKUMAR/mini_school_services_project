package com.school.course.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseSummaryDto {
    private Long id;
    private String courseCode;
    private String courseName;
    private Integer credits;
    private String instructor;
    private Integer availableSeats;
    private String status;
}