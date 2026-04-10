package com.school.attendance.entity;

public enum AttendanceStatus {
    PRESENT("Student was present"),
    ABSENT("Student was absent"),
    LATE("Student was late"),
    EXCUSED("Student was excused"),
    SICK_LEAVE("Student on sick leave"),
    PERSONAL_LEAVE("Student on personal leave");

    private final String description;

    AttendanceStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
