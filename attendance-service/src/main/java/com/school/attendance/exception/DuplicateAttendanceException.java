package com.school.attendance.exception;

import com.school.common.exception.BusinessException;

public class DuplicateAttendanceException extends BusinessException {

    public DuplicateAttendanceException(Long studentId, Long courseId, String date) {
        super(
                String.format("Attendance already marked for student %d in course %d on %s. " +
                                "Once marked, attendance cannot be modified or overwritten.",
                        studentId, courseId, date),
                "DUPLICATE_ATTENDANCE",
                409
        );
    }
}