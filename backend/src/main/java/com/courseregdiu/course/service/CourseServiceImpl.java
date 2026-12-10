package com.courseregdiu.course.service;

import com.courseregdiu.common.exception.ResourceNotFoundException;
import com.courseregdiu.course.dto.CourseDto;
import com.courseregdiu.course.dto.SectionDto;
import com.courseregdiu.course.dto.SemesterDto;
import com.courseregdiu.course.entity.BatchSemesterCourse;
import com.courseregdiu.course.entity.Course;
import com.courseregdiu.course.entity.Section;
import com.courseregdiu.course.entity.Semester;
import com.courseregdiu.course.repository.BatchSemesterCourseRepository;
import com.courseregdiu.course.repository.CourseRepository;
import com.courseregdiu.course.repository.SectionRepository;
import com.courseregdiu.course.repository.SemesterRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
public class CourseServiceImpl implements CourseService {

    private final SemesterRepository semesterRepository;
    private final CourseRepository courseRepository;
    private final SectionRepository sectionRepository;
    private final BatchSemesterCourseRepository batchSemesterCourseRepository;

    public CourseServiceImpl(
            SemesterRepository semesterRepository,
            CourseRepository courseRepository,
            SectionRepository sectionRepository,
            BatchSemesterCourseRepository batchSemesterCourseRepository
    ) {
        this.semesterRepository = semesterRepository;
        this.courseRepository = courseRepository;
        this.sectionRepository = sectionRepository;
        this.batchSemesterCourseRepository = batchSemesterCourseRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SemesterDto> getAllSemesters() {
        return semesterRepository.findAllByOrderByActiveDescTermYearDesc().stream()
                .map(CourseServiceImpl::toSemesterDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Semester> getActiveSemesterOptional() {
        return semesterRepository.findFirstByActiveTrue();
    }

    @Override
    @Transactional(readOnly = true)
    public Semester requireActiveSemester() {
        return semesterRepository.findFirstByActiveTrue()
                .orElseThrow(() -> new ResourceNotFoundException("No active registration semester is currently configured."));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseDto> getCourses(UUID semesterId, String batch, String query, String category, boolean eligibleOnly) {
        UUID targetSemesterId = semesterId != null ? semesterId : requireActiveSemester().getId();
        String normBatch = batch != null ? batch.replaceAll("\\D+", "") : "";

        Set<UUID> eligibleIds = new HashSet<>();
        boolean hasBatchFilter = !normBatch.isEmpty();
        if (hasBatchFilter) {
            for (BatchSemesterCourse bsc : batchSemesterCourseRepository
                    .findBySemesterIdAndBatchCodeAndActiveTrue(targetSemesterId, normBatch)) {
                eligibleIds.add(bsc.getCourse().getId());
            }
        }

        List<Section> semesterSections = sectionRepository.findBySemesterIdOrderBySectionNameAsc(targetSemesterId);
        Map<UUID, List<SectionDto>> sectionsByCourse = new HashMap<>();
        for (Section sec : semesterSections) {
            sectionsByCourse.computeIfAbsent(sec.getCourse().getId(), k -> new ArrayList<>()).add(toSectionDto(sec));
        }

        String normalizedQuery = query == null ? "" : query.trim().toLowerCase().replaceAll("[-\\s]+", "");

        return courseRepository.findByActiveTrueOrderByCodeAsc().stream()
                .filter(course -> !eligibleOnly || (hasBatchFilter && eligibleIds.contains(course.getId())))
                .filter(course -> category == null || category.isBlank() || "all".equalsIgnoreCase(category)
                        || course.getCategory().equalsIgnoreCase(category))
                .filter(course -> {
                    if (normalizedQuery.isEmpty()) {
                        return true;
                    }
                    String codeNorm = course.getCode().toLowerCase().replaceAll("[-\\s]+", "");
                    String titleNorm = course.getTitle().toLowerCase().replaceAll("[-\\s]+", "");
                    return codeNorm.contains(normalizedQuery) || titleNorm.contains(normalizedQuery);
                })
                .map(course -> toCourseDto(
                        course,
                        !hasBatchFilter || eligibleIds.contains(course.getId()),
                        sectionsByCourse.getOrDefault(course.getId(), List.of())
                ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CourseDto getCourseById(UUID courseId, UUID semesterId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found."));
        UUID targetSemesterId = semesterId != null ? semesterId : requireActiveSemester().getId();
        List<SectionDto> sections = sectionRepository
                .findBySemesterIdAndCourseIdOrderBySectionNameAsc(targetSemesterId, courseId)
                .stream()
                .map(CourseServiceImpl::toSectionDto)
                .toList();
        return toCourseDto(course, true, sections);
    }

    public static SemesterDto toSemesterDto(Semester s) {
        return new SemesterDto(
                s.getId(),
                s.getTermYear(),
                s.getSeason() != null ? s.getSeason().getDbValue() : null,
                s.getName(),
                s.getDisplayLabel(),
                s.isActive(),
                s.getRegistrationStartsAt(),
                s.getRegistrationEndsAt()
        );
    }

    public static SectionDto toSectionDto(Section sec) {
        return new SectionDto(
                sec.getId(),
                sec.getCourse().getId(),
                sec.getSemester().getId(),
                sec.getSectionName(),
                sec.getCapacity(),
                sec.getEnrolledCount(),
                sec.getRoom(),
                sec.getInstructorName(),
                sec.getSchedule()
        );
    }

    private static CourseDto toCourseDto(Course c, boolean eligible, List<SectionDto> sections) {
        return new CourseDto(
                c.getId(),
                c.getCode(),
                c.getTitle(),
                c.getCredits(),
                c.getDepartment(),
                c.getCategory(),
                c.getTheoryCredits(),
                c.getLabCredits(),
                c.getSpecializationGroup(),
                c.getDescription(),
                eligible,
                sections
        );
    }
}
