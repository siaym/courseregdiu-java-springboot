package com.courseregdiu.course.repository;

import com.courseregdiu.course.entity.Section;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SectionRepository extends JpaRepository<Section, UUID> {
    List<Section> findBySemesterIdAndCourseIdOrderBySectionNameAsc(UUID semesterId, UUID courseId);
    List<Section> findBySemesterIdOrderBySectionNameAsc(UUID semesterId);
    Optional<Section> findBySemesterIdAndCourseIdAndSectionNameIgnoreCase(UUID semesterId, UUID courseId, String sectionName);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Section s WHERE s.id IN :ids ORDER BY s.id ASC")
    List<Section> findAllByIdInForUpdate(@Param("ids") List<UUID> ids);
}
