package com.school.common.dto.enums;

public enum Role {
    ADMIN("Administrator - Full access"),
    STAFF("Staff Member - Limited access");

    private final String description;

    Role(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public boolean isAdmin() {
        return this == ADMIN;
    }

    public boolean isStaff() {
        return this == STAFF;
    }
}