package com.school.common.exception;

import lombok.Getter;
import java.util.Map;

@Getter
public class ValidationException extends BusinessException {
    private final Map<String, String> validationErrors;

    public ValidationException(String message, Map<String, String> validationErrors) {
        super(message, "VALIDATION_ERROR", 400);
        this.validationErrors = validationErrors;
    }
}