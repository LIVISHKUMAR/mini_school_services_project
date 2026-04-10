package com.school.enrollment.entity;

public enum EnrollmentStatus {
    ACTIVE("Currently enrolled"),
    DROPPED("Student dropped the course"),
    COMPLETED("Course completed successfully"),
    FAILED("Student failed the course"),
    WITHDRAWN("Student withdrew with permission");

    private final String description;

    EnrollmentStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
