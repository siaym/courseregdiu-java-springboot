package com.courseregdiu.course.repository;

import com.courseregdiu.course.entity.BatchSemesterCourse;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BatchSemesterCourseRepository extends JpaRepository<BatchSemesterCourse, UUID> {
    @EntityGraph(attributePaths = {"course", "semester"})
    List<BatchSemesterCourse> findBySemesterIdAndBatchCodeAndActiveTrue(UUID semesterId, String batchCode);

    @EntityGraph(attributePaths = {"course", "semester"})
    List<BatchSemesterCourse> findBySemesterIdAndActiveTrueOrderByBatchCodeAsc(UUID semesterId);

    boolean existsBySemesterIdAndBatchCodeAndCourseIdAndActiveTrue(UUID semesterId, String batchCode, UUID courseId);

    Optional<BatchSemesterCourse> findBySemesterIdAndBatchCodeAndCourseId(UUID semesterId, String batchCode, UUID courseId);
}
