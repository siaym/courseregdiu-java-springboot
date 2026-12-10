package com.courseregdiu.course.service;

import com.courseregdiu.course.dto.CourseDto;
import com.courseregdiu.course.dto.SemesterDto;
import com.courseregdiu.course.entity.Semester;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Abstraction for academic catalog, semester, and batch eligibility queries.
 */
public interface CourseService {
    List<SemesterDto> getAllSemesters();
    Optional<Semester> getActiveSemesterOptional();
    Semester requireActiveSemester();
    List<CourseDto> getCourses(UUID semesterId, String batch, String query, String category, boolean eligibleOnly);
    CourseDto getCourseById(UUID courseId, UUID semesterId);
}
