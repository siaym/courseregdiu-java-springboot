package com.courseregdiu.advisor.repository;

import com.courseregdiu.advisor.entity.AdvisorAssignmentRule;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AdvisorAssignmentRuleRepository extends JpaRepository<AdvisorAssignmentRule, UUID> {
    @EntityGraph(attributePaths = {"advisor", "semester"})
    List<AdvisorAssignmentRule> findBySemesterIdAndActiveTrueOrderByCreatedAtDesc(UUID semesterId);

    @EntityGraph(attributePaths = {"advisor", "semester"})
    List<AdvisorAssignmentRule> findByActiveTrueOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = {"advisor", "semester"})
    List<AdvisorAssignmentRule> findAllByOrderByCreatedAtDesc();
}
