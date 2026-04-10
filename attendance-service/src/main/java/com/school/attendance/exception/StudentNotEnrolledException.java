package com.school.attendance.exception;

import com.school.common.exception.BusinessException;

public class StudentNotEnrolledException extends BusinessException {

    public StudentNotEnrolledException(Long studentId, Long courseId) {
        super(
                String.format("Student %d is not enrolled in course %d. " +
                                "Attendance can only be marked for enrolled students.",
                        studentId, courseId),
                "STUDENT_NOT_ENROLLED",
                400
        );
    }
}