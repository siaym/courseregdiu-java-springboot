package com.courseregdiu.enums;

import com.fasterxml.jackson.annotation.JsonValue;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Lifecycle states of a student registration application.
 * Encapsulates valid state transitions per role.
 */
public enum ApplicationStatus {
    DRAFT("draft"),
    PENDING_ADVISOR("pending_advisor"),
    APPROVED("approved"),
    REJECTED("rejected"),
    DROPPED("dropped");

    private static final Map<ApplicationStatus, Set<ApplicationStatus>> STUDENT_TRANSITIONS =
            new EnumMap<>(ApplicationStatus.class);
    private static final Map<ApplicationStatus, Set<ApplicationStatus>> ADVISOR_TRANSITIONS =
            new EnumMap<>(ApplicationStatus.class);

    static {
        STUDENT_TRANSITIONS.put(DRAFT, EnumSet.of(DRAFT, PENDING_ADVISOR, DROPPED));
        STUDENT_TRANSITIONS.put(REJECTED, EnumSet.of(DRAFT, PENDING_ADVISOR, DROPPED));
        STUDENT_TRANSITIONS.put(PENDING_ADVISOR, EnumSet.of(DRAFT, PENDING_ADVISOR));
        STUDENT_TRANSITIONS.put(APPROVED, EnumSet.noneOf(ApplicationStatus.class));
        STUDENT_TRANSITIONS.put(DROPPED, EnumSet.of(DRAFT, PENDING_ADVISOR));

        ADVISOR_TRANSITIONS.put(PENDING_ADVISOR, EnumSet.of(APPROVED, REJECTED));
        ADVISOR_TRANSITIONS.put(DRAFT, EnumSet.noneOf(ApplicationStatus.class));
        ADVISOR_TRANSITIONS.put(APPROVED, EnumSet.noneOf(ApplicationStatus.class));
        ADVISOR_TRANSITIONS.put(REJECTED, EnumSet.noneOf(ApplicationStatus.class));
        ADVISOR_TRANSITIONS.put(DROPPED, EnumSet.noneOf(ApplicationStatus.class));
    }

    private final String dbValue;

    ApplicationStatus(String dbValue) {
        this.dbValue = dbValue;
    }

    @JsonValue
    public String getDbValue() {
        return dbValue;
    }

    public boolean canTransitionTo(ApplicationStatus target, UserRole actor) {
        if (target == null || actor == null) {
            return false;
        }
        if (actor == UserRole.STUDENT) {
            return STUDENT_TRANSITIONS.getOrDefault(this, EnumSet.noneOf(ApplicationStatus.class)).contains(target);
        }
        if (actor == UserRole.ADVISOR) {
            return ADVISOR_TRANSITIONS.getOrDefault(this, EnumSet.noneOf(ApplicationStatus.class)).contains(target);
        }
        return false;
    }

    public static ApplicationStatus fromDbValue(String value) {
        if (value == null) {
            return null;
        }
        for (ApplicationStatus status : values()) {
            if (status.dbValue.equalsIgnoreCase(value.trim()) || status.name().equalsIgnoreCase(value.trim())) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown application status: " + value);
    }
}
