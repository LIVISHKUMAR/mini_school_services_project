package com.school.enrollment.exception;

public class ServiceUnavailableException extends RuntimeException {
    
    public ServiceUnavailableException() {
        super();
    }
    
    public ServiceUnavailableException(String message) {
        super(message);
    }
    
    public ServiceUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
