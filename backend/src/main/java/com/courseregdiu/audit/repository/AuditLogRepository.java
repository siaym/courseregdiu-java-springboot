package com.courseregdiu.audit.repository;

import com.courseregdiu.audit.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AuditLogRepository extends JpaRepository<AuditLog, UUID> {
    List<AuditLog> findTop100ByOrderByCreatedAtDesc();
    Page<AuditLog> findAllByOrderByCreatedAtDesc(Pageable pageable);
    Page<AuditLog> findByActionIgnoreCaseOrderByCreatedAtDesc(String action, Pageable pageable);
    Page<AuditLog> findByEntityTypeIgnoreCaseOrderByCreatedAtDesc(String entityType, Pageable pageable);
}
