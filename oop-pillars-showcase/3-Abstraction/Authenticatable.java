package com.courseregdiu.interfaces;

import com.courseregdiu.enums.UserRole;
import java.util.UUID;

/**
 * Abstraction for any institutional user entity that can authenticate into CourseRegDIU.
 */
public interface Authenticatable {
    UUID getId();
    String getEmail();
    UserRole getRole();
    boolean isActiveForLogin();
}
