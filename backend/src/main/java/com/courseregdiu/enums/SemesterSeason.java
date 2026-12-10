package com.courseregdiu.enums;

import com.fasterxml.jackson.annotation.JsonValue;

/**
 * Academic semester seasons at DIU.
 */
public enum SemesterSeason {
    SPRING("spring"),
    SUMMER("summer"),
    FALL("fall");

    private final String dbValue;

    SemesterSeason(String dbValue) {
        this.dbValue = dbValue;
    }

    @JsonValue
    public String getDbValue() {
        return dbValue;
    }

    public static SemesterSeason fromDbValue(String value) {
        if (value == null) {
            return null;
        }
        for (SemesterSeason season : values()) {
            if (season.dbValue.equalsIgnoreCase(value.trim()) || season.name().equalsIgnoreCase(value.trim())) {
                return season;
            }
        }
        throw new IllegalArgumentException("Unknown semester season: " + value);
    }
}
