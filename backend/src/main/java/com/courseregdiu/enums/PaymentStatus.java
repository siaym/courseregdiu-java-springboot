package com.courseregdiu.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum PaymentStatus {
    AWAITING_VERIFICATION("awaiting_verification"),
    CLEARED("cleared"),
    NOT_CLEARED("not_cleared");

    private final String dbValue;

    PaymentStatus(String dbValue) {
        this.dbValue = dbValue;
    }

    @JsonValue
    public String getDbValue() {
        return dbValue;
    }

    public static PaymentStatus fromDbValue(String value) {
        if (value == null || value.isBlank()) {
            return AWAITING_VERIFICATION;
        }
        for (PaymentStatus s : values()) {
            if (s.dbValue.equalsIgnoreCase(value.trim()) || s.name().equalsIgnoreCase(value.trim())) {
                return s;
            }
        }
        throw new IllegalArgumentException("Unknown payment status: " + value);
    }
}
