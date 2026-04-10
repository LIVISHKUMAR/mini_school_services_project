package com.school.common.exception;

public class DuplicateAttendanceException extends BusinessException {

    public DuplicateAttendanceException(Long studentId, Long courseId, String date) {
        super(
                String.format("Attendance already marked for student %d in course %d on %s. Cannot modify or overwrite.",
                        studentId, courseId, date),
                "DUPLICATE_ATTENDANCE",
                409
        );
    }
}