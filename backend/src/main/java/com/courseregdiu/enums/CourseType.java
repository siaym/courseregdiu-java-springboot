package com.courseregdiu.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Classification of a selected course within a registration application.
 */
public enum CourseType {
    GENERAL("general"),
    RETAKE("retake");

    private final String dbValue;

    CourseType(String dbValue) {
        this.dbValue = dbValue;
    }

    @JsonValue
    public String getDbValue() {
        return dbValue;
    }

    public static CourseType fromDbValue(String value) {
        if (value == null || value.isBlank()) {
            return GENERAL;
        }
        for (CourseType type : values()) {
            if (type.dbValue.equalsIgnoreCase(value.trim()) || type.name().equalsIgnoreCase(value.trim())) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown course type: " + value);
    }
}
