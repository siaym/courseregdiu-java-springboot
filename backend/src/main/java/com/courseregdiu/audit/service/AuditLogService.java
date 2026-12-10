package com.courseregdiu.audit.service;

import com.courseregdiu.audit.entity.AuditLog;
import com.courseregdiu.audit.repository.AuditLogRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class AuditLogService {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private final AuditLogRepository auditLogRepository;

    public AuditLogService(AuditLogRepository auditLogRepository) {
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public void log(UUID actorId, String actorEmail, String action, String entityType, String entityId, String reason, String details) {
        auditLogRepository.save(new AuditLog(actorId, actorEmail, action, entityType, entityId, reason, details));
    }

    @Transactional
    public void logWithSnapshot(
            UUID actorId,
            String actorEmail,
            String action,
            String entityType,
            String entityId,
            String reason,
            String details,
            Object beforeObj,
            Object afterObj
    ) {
        auditLogRepository.save(new AuditLog(
                actorId,
                actorEmail,
                action,
                entityType,
                entityId,
                reason,
                details,
                toJson(beforeObj),
                toJson(afterObj)
        ));
    }

    @Transactional(readOnly = true)
    public List<AuditLog> getRecentLogs() {
        return auditLogRepository.findTop100ByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public Page<AuditLog> getPagedLogs(String action, String entityType, int page, int size) {
        PageRequest pageable = PageRequest.of(Math.max(0, page), Math.min(Math.max(1, size), 200));
        if (action != null && !action.isBlank()) {
            return auditLogRepository.findByActionIgnoreCaseOrderByCreatedAtDesc(action.trim(), pageable);
        }
        if (entityType != null && !entityType.isBlank()) {
            return auditLogRepository.findByEntityTypeIgnoreCaseOrderByCreatedAtDesc(entityType.trim(), pageable);
        }
        return auditLogRepository.findAllByOrderByCreatedAtDesc(pageable);
    }

    private static String toJson(Object obj) {
        if (obj == null) return null;
        if (obj instanceof String str) return str;
        try {
            return MAPPER.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            return String.valueOf(obj);
        }
    }
}
