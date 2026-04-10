package com.school.enrollment.exception;

public class CourseFullException extends RuntimeException {
    
    public CourseFullException() {
        super();
    }
    
    public CourseFullException(String message) {
        super(message);
    }
    
    public CourseFullException(String message, Throwable cause) {
        super(message, cause);
    }
}
