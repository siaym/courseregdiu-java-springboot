package com.courseregdiu.advisor.repository;

import com.courseregdiu.advisor.entity.Advisor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AdvisorRepository extends JpaRepository<Advisor, UUID> {
    Optional<Advisor> findByFacultyIdIgnoreCase(String facultyId);
}
