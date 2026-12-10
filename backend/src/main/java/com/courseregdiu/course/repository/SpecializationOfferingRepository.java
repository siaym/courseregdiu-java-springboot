package com.courseregdiu.course.repository;

import com.courseregdiu.course.entity.SpecializationOffering;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpecializationOfferingRepository extends JpaRepository<SpecializationOffering, UUID> {
    @EntityGraph(attributePaths = {"semester"})
    List<SpecializationOffering> findBySemesterIdOrderBySpecializationGroupAsc(UUID semesterId);

    Optional<SpecializationOffering> findBySemesterIdAndSpecializationGroupIgnoreCase(UUID semesterId, String specializationGroup);
}
