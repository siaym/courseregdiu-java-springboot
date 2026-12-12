package com.courseregdiu.interfaces;

import com.courseregdiu.enums.UserRole;
import java.util.UUID;

/**
 * Polymorphic strategy interface for role-specific dashboard data resolution.
 */
public interface DashboardProvider {
    boolean supports(UserRole role);
    Object buildDashboard(UUID userId);
}
