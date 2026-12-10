package com.courseregdiu.common.response;

import com.courseregdiu.common.exception.UnauthorizedAccessException;
import com.courseregdiu.interfaces.DashboardProvider;
import com.courseregdiu.security.AuthenticatedUser;
import com.courseregdiu.security.SecurityUtils;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * Provides health check and polymorphic role-based dashboard dispatch.
 */
@RestController
@RequestMapping("/api")
public class HealthAndDashboardController {

    private final List<DashboardProvider> dashboardProviders;

    public HealthAndDashboardController(List<DashboardProvider> dashboardProviders) {
        this.dashboardProviders = dashboardProviders;
    }

    @GetMapping("/health")
    public ResponseEntity<ApiResponse<Map<String, String>>> health() {
        return ResponseEntity.ok(ApiResponse.ok(Map.of("status", "UP", "service", "courseregdiu-backend")));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Object>> unifiedDashboard() {
        AuthenticatedUser user = SecurityUtils.requireCurrentUser();
        DashboardProvider provider = dashboardProviders.stream()
                .filter(p -> p.supports(user.getRole()))
                .findFirst()
                .orElseThrow(() -> new UnauthorizedAccessException("No dashboard provider for role: " + user.getRole()));

        return ResponseEntity.ok(ApiResponse.ok(provider.buildDashboard(user.getId())));
    }
}
