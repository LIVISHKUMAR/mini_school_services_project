package com.school.common.dto.enums;

public enum AttendanceStatus {
    PRESENT("Student was present"),
    ABSENT("Student was absent"),
    LATE("Student arrived late");

    private final String description;

    AttendanceStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}