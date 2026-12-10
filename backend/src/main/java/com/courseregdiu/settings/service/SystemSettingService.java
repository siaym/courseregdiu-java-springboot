package com.courseregdiu.settings.service;

import com.courseregdiu.audit.service.AuditLogService;
import com.courseregdiu.settings.entity.SystemSetting;
import com.courseregdiu.settings.repository.SystemSettingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Service
public class SystemSettingService {

    public static final String KEY_EMAIL_AUTH_ENABLED = "email_auth_enabled";
    public static final String KEY_DEMO_BYPASS_ENABLED = "demo_bypass_enabled";

    private final SystemSettingRepository systemSettingRepository;
    private final AuditLogService auditLogService;

    public SystemSettingService(SystemSettingRepository systemSettingRepository, AuditLogService auditLogService) {
        this.systemSettingRepository = systemSettingRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public boolean isEmailAuthEnabled() {
        return systemSettingRepository.findById(KEY_EMAIL_AUTH_ENABLED)
                .map(s -> Boolean.parseBoolean(s.getSettingValue()))
                .orElse(true);
    }

    @Transactional(readOnly = true)
    public boolean isDemoBypassEnabled() {
        return systemSettingRepository.findById(KEY_DEMO_BYPASS_ENABLED)
                .map(s -> Boolean.parseBoolean(s.getSettingValue()))
                .orElse(false);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getPublicSettings() {
        return Map.of(
                "emailAuthEnabled", isEmailAuthEnabled(),
                "demoBypassEnabled", isDemoBypassEnabled(),
                "allowedEmailDomain", "diu.edu.bd"
        );
    }

    @Transactional
    public Map<String, Object> updateSetting(String key, boolean enabled, UUID adminId, String adminEmail) {
        SystemSetting setting = systemSettingRepository.findById(key)
                .orElse(new SystemSetting(key, String.valueOf(enabled), "System feature toggle", adminId));
        setting.updateValue(String.valueOf(enabled), adminId);
        systemSettingRepository.save(setting);
        auditLogService.log(adminId, adminEmail, "UPDATE_SYSTEM_SETTING", "system_setting", key,
                "Toggled " + key + " to " + enabled, null);
        return getPublicSettings();
    }
}
