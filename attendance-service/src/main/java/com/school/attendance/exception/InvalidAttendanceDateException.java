package com.school.attendance.exception;

import com.school.common.exception.BusinessException;

public class InvalidAttendanceDateException extends BusinessException {

    public InvalidAttendanceDateException(String message) {
        super(message, "INVALID_ATTENDANCE_DATE", 400);
    }
}