package com.courseregdiu.registration.repository;

import com.courseregdiu.registration.entity.PaymentClearanceAudit;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PaymentClearanceAuditRepository extends JpaRepository<PaymentClearanceAudit, UUID> {
    @EntityGraph(attributePaths = {"student", "semester"})
    List<PaymentClearanceAudit> findTop100ByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"student", "semester"})
    List<PaymentClearanceAudit> findByStudentIdAndSemesterIdOrderByCreatedAtDesc(UUID studentId, UUID semesterId);
}
