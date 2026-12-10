package com.courseregdiu.registration.repository;

import com.courseregdiu.registration.entity.PaymentClearance;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PaymentClearanceRepository extends JpaRepository<PaymentClearance, UUID> {
    Optional<PaymentClearance> findByStudentIdAndSemesterId(UUID studentId, UUID semesterId);

    @EntityGraph(attributePaths = {"student", "semester"})
    List<PaymentClearance> findBySemesterIdOrderByUpdatedAtDesc(UUID semesterId);
}
