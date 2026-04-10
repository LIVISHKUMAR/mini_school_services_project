package com.school.course.entity;

public enum CourseStatus {
    DRAFT("Course is in draft mode"),
    ACTIVE("Course is active and open for enrollment"),
    FULL("Course has reached maximum capacity"),
    CLOSED("Course is closed"),
    COMPLETED("Course has been completed"),
    CANCELLED("Course has been cancelled");

    private final String description;

    CourseStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
