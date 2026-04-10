package com.school.course.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.*;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseRequestDto {

    @NotBlank(message = "Course code is required")
    @Pattern(regexp = "^[A-Z]{2,4}[0-9]{3,4}$",
            message = "Course code must be format: DeptCode+Number (e.g., CS101, MATH201)")
    private String courseCode;

    @NotBlank(message = "Course name is required")
    @Size(min = 3, max = 100, message = "Course name must be between 3 and 100 characters")
    private String courseName;

    @Size(max = 2000, message = "Description cannot exceed 2000 characters")
    private String description;

    @NotNull(message = "Credits are required")
    @Min(value = 1, message = "Credits must be at least 1")
    @Max(value = 6, message = "Credits cannot exceed 6")
    private Integer credits;

    @NotBlank(message = "Department is required")
    private String department;

    private String instructor;

    @Min(value = 1, message = "Maximum capacity must be at least 1")
    @Max(value = 200, message = "Maximum capacity cannot exceed 200")
    private Integer maxCapacity;

    private LocalDate startDate;

    private LocalDate endDate;

    private String schedule;

    private String room;

    private String prerequisites;
}