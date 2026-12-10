package com.courseregdiu.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Institutional user roles across the complete CourseRegDIU platform.
 */
public enum UserRole {
    STUDENT("student"),
    ADVISOR("advisor"),
    DEPARTMENT_HEAD("department_head"),
    ADMIN("admin");

    private final String dbValue;

    UserRole(String dbValue) {
        this.dbValue = dbValue;
    }

    @JsonValue
    public String getDbValue() {
        return dbValue;
    }

    public String getAuthority() {
        return "ROLE_" + name();
    }

    public boolean isAcademicDemoRole() {
        return this == STUDENT || this == ADVISOR || this == ADMIN || this == DEPARTMENT_HEAD;
    }

    public static UserRole fromDbValue(String value) {
        if (value == null) {
            return null;
        }
        for (UserRole role : values()) {
            if (role.dbValue.equalsIgnoreCase(value.trim()) || role.name().equalsIgnoreCase(value.trim())) {
                return role;
            }
        }
        throw new IllegalArgumentException("Unknown user role: " + value);
    }
}
