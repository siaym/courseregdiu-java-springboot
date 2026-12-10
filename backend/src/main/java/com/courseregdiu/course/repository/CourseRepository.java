package com.courseregdiu.course.repository;

import com.courseregdiu.course.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CourseRepository extends JpaRepository<Course, UUID> {
    List<Course> findByActiveTrueOrderByCodeAsc();
    List<Course> findAllByOrderByCodeAsc();
    java.util.Optional<Course> findByCodeIgnoreCase(String code);
}
