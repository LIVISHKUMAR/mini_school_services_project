package com.school.common.dto.request;

import lombok.Data;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;

@Data
public class EnrollmentRequest {

    @NotNull(message = "Student ID is required")
    private Long studentId;

    @NotNull(message = "Course ID is required")
    private Long courseId;

    private LocalDate enrollmentDate;

    public EnrollmentRequest() {
        this.enrollmentDate = LocalDate.now();
    }
}