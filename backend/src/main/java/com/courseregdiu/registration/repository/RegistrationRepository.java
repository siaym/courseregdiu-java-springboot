package com.courseregdiu.registration.repository;

import com.courseregdiu.registration.entity.Registration;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RegistrationRepository extends JpaRepository<Registration, UUID> {

    @EntityGraph(attributePaths = {"items", "items.course", "items.section", "student", "advisor", "semester"})
    Optional<Registration> findByStudentIdAndSemesterId(UUID studentId, UUID semesterId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Registration r WHERE r.student.id = :studentId AND r.semester.id = :semesterId")
    Optional<Registration> findByStudentIdAndSemesterIdForUpdate(
            @Param("studentId") UUID studentId,
            @Param("semesterId") UUID semesterId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Registration r WHERE r.id = :id")
    Optional<Registration> findByIdForUpdate(@Param("id") UUID id);

    @EntityGraph(attributePaths = {"items", "items.course", "items.section", "student", "advisor", "semester"})
    List<Registration> findByStudentIdOrderByCreatedAtDesc(UUID studentId);

    @EntityGraph(attributePaths = {"items", "items.course", "items.section", "student", "advisor", "semester"})
    List<Registration> findBySemesterIdAndAdvisorId(UUID semesterId, UUID advisorId);

    @EntityGraph(attributePaths = {"items", "items.course", "items.section", "student", "advisor", "semester"})
    Optional<Registration> findWithDetailsById(UUID id);

    @EntityGraph(attributePaths = {"items", "items.course", "items.section", "student", "advisor", "semester"})
    List<Registration> findAllByOrderByCreatedAtDesc();
}
