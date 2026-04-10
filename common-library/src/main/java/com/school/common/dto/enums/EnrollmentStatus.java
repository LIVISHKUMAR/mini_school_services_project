package com.school.common.dto.enums;

public enum EnrollmentStatus {
    ACTIVE("Currently enrolled"),
    DROPPED("Student dropped the course"),
    COMPLETED("Course completed successfully");

    private final String description;

    EnrollmentStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}