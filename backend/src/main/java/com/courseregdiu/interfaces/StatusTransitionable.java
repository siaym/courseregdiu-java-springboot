package com.courseregdiu.interfaces;

import com.courseregdiu.enums.ApplicationStatus;
import com.courseregdiu.enums.UserRole;

/**
 * Contract for stateful domain entities whose lifecycle transitions are governed by role rules.
 */
public interface StatusTransitionable {
    ApplicationStatus getStatus();
    void validateTransition(ApplicationStatus nextStatus, UserRole actor);
}
