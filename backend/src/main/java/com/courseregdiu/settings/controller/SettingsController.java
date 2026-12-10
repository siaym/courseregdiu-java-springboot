package com.courseregdiu.settings.controller;

import com.courseregdiu.common.response.ApiResponse;
import com.courseregdiu.security.AuthenticatedUser;
import com.courseregdiu.security.SecurityUtils;
import com.courseregdiu.settings.service.SystemSettingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class SettingsController {

    private final SystemSettingService systemSettingService;

    public SettingsController(SystemSettingService systemSettingService) {
        this.systemSettingService = systemSettingService;
    }

    @GetMapping("/settings/public")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getPublicSettings() {
        return ResponseEntity.ok(ApiResponse.ok(systemSettingService.getPublicSettings()));
    }

    @GetMapping("/admin/settings")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAdminSettings() {
        return ResponseEntity.ok(ApiResponse.ok(systemSettingService.getPublicSettings()));
    }

    private static final java.util.Set<String> ALLOWED_SETTING_KEYS = java.util.Set.of(
            SystemSettingService.KEY_EMAIL_AUTH_ENABLED,
            SystemSettingService.KEY_DEMO_BYPASS_ENABLED
    );

    @PatchMapping("/admin/settings")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateAdminSetting(@RequestBody Map<String, Object> body) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        String key = String.valueOf(body.getOrDefault("key", SystemSettingService.KEY_EMAIL_AUTH_ENABLED)).trim();
        if (!ALLOWED_SETTING_KEYS.contains(key)) {
            throw new com.courseregdiu.common.exception.BusinessValidationException("Unsupported setting key: " + key);
        }
        boolean enabled = Boolean.parseBoolean(String.valueOf(body.getOrDefault("enabled", true)));
        return ResponseEntity.ok(ApiResponse.ok(
                "System setting updated.",
                systemSettingService.updateSetting(key, enabled, admin.getId(), admin.getEmail())
        ));
    }
}
