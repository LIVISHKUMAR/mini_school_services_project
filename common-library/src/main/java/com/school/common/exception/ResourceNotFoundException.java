package com.school.common.exception;

public class ResourceNotFoundException extends BusinessException {

    public ResourceNotFoundException(String resourceName, Long id) {
        super(
                String.format("%s not found with id: %d", resourceName, id),
                "RESOURCE_NOT_FOUND",
                404
        );
    }

    public ResourceNotFoundException(String resourceName, String fieldName, Object value) {
        super(
                String.format("%s not found with %s: %s", resourceName, fieldName, value),
                "RESOURCE_NOT_FOUND",
                404
        );
    }
}