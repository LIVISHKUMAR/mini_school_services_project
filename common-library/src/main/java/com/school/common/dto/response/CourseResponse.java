package com.school.common.dto.response;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CourseResponse {
    private Long id;
    private String courseCode;
    private String courseName;
    private String description;
    private Integer credits;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}