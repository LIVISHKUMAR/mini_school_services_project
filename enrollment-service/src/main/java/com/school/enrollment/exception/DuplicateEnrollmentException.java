package com.school.enrollment.exception;

import com.school.common.exception.BusinessException;

public class DuplicateEnrollmentException extends BusinessException {

    public DuplicateEnrollmentException(Long studentId, Long courseId) {
        super(
                String.format("Student %d is already enrolled in course %d", studentId, courseId),
                "DUPLICATE_ENROLLMENT",
                409
        );
    }
}