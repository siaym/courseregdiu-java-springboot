package com.courseregdiu.course.repository;

import com.courseregdiu.course.entity.Semester;
import com.courseregdiu.enums.SemesterSeason;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SemesterRepository extends JpaRepository<Semester, UUID> {
    Optional<Semester> findFirstByActiveTrue();
    Optional<Semester> findByCodeIgnoreCase(String code);
    Optional<Semester> findByTermYearAndSeason(Integer termYear, SemesterSeason season);
    List<Semester> findAllByOrderByActiveDescTermYearDesc();
}
