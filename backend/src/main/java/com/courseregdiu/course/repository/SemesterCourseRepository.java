package com.courseregdiu.course.repository;

import com.courseregdiu.course.entity.SemesterCourse;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SemesterCourseRepository extends JpaRepository<SemesterCourse, UUID> {
    @EntityGraph(attributePaths = {"semester", "course"})
    List<SemesterCourse> findBySemesterIdOrderByCreatedAtDesc(UUID semesterId);

    Optional<SemesterCourse> findBySemesterIdAndCourseId(UUID semesterId, UUID courseId);
}
