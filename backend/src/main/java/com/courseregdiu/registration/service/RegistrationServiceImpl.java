package com.courseregdiu.registration.service;

import com.courseregdiu.audit.service.AuditLogService;
import com.courseregdiu.common.exception.BusinessValidationException;
import com.courseregdiu.common.exception.DuplicateApplicationException;
import com.courseregdiu.common.exception.InvalidApplicationStateException;
import com.courseregdiu.common.exception.ResourceNotFoundException;
import com.courseregdiu.common.exception.UnauthorizedAccessException;
import com.courseregdiu.course.entity.Course;
import com.courseregdiu.course.entity.Section;
import com.courseregdiu.course.entity.Semester;
import com.courseregdiu.course.repository.BatchSemesterCourseRepository;
import com.courseregdiu.course.repository.CourseRepository;
import com.courseregdiu.course.repository.SectionRepository;
import com.courseregdiu.course.service.CourseService;
import com.courseregdiu.enums.ApplicationStatus;
import com.courseregdiu.enums.CourseType;
import com.courseregdiu.notification.service.EmailNotificationService;
import com.courseregdiu.registration.dto.CourseSelectionItemRequest;
import com.courseregdiu.registration.dto.RegistrationApplicationResponse;
import com.courseregdiu.registration.dto.SubmitRegistrationRequest;
import com.courseregdiu.registration.entity.Registration;
import com.courseregdiu.registration.entity.RegistrationItem;
import com.courseregdiu.registration.repository.RegistrationRepository;
import com.courseregdiu.student.entity.Student;
import com.courseregdiu.student.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class RegistrationServiceImpl implements RegistrationService {

    private final RegistrationRepository registrationRepository;
    private final StudentRepository studentRepository;
    private final CourseService courseService;
    private final CourseRepository courseRepository;
    private final SectionRepository sectionRepository;
    private final BatchSemesterCourseRepository batchSemesterCourseRepository;
    private final EmailNotificationService emailNotificationService;
    private final AuditLogService auditLogService;
    private final RegistrationMapper registrationMapper;

    public RegistrationServiceImpl(
            RegistrationRepository registrationRepository,
            StudentRepository studentRepository,
            CourseService courseService,
            CourseRepository courseRepository,
            SectionRepository sectionRepository,
            BatchSemesterCourseRepository batchSemesterCourseRepository,
            EmailNotificationService emailNotificationService,
            AuditLogService auditLogService,
            RegistrationMapper registrationMapper
    ) {
        this.registrationRepository = registrationRepository;
        this.studentRepository = studentRepository;
        this.courseService = courseService;
        this.courseRepository = courseRepository;
        this.sectionRepository = sectionRepository;
        this.batchSemesterCourseRepository = batchSemesterCourseRepository;
        this.emailNotificationService = emailNotificationService;
        this.auditLogService = auditLogService;
        this.registrationMapper = registrationMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegistrationApplicationResponse> getStudentApplications(UUID studentId) {
        requireStudent(studentId);
        return registrationRepository.findByStudentIdOrderByCreatedAtDesc(studentId).stream()
                .map(registrationMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RegistrationApplicationResponse getStudentApplicationById(UUID studentId, UUID registrationId) {
        requireStudent(studentId);
        Registration reg = registrationRepository.findWithDetailsById(registrationId)
                .orElseThrow(() -> new ResourceNotFoundException("Registration application not found."));

        if (!reg.isOwnedByStudent(studentId)) {
            throw new UnauthorizedAccessException("You are not authorized to access another student's application.");
        }
        return registrationMapper.toResponse(reg);
    }

    @Override
    @Transactional
    public RegistrationApplicationResponse submitApplication(UUID studentId, SubmitRegistrationRequest request) {
        Student student = requireStudent(studentId);
        Semester activeSemester = courseService.requireActiveSemester();

        if (request.getSemesterId() != null && !request.getSemesterId().equals(activeSemester.getId())) {
            throw new BusinessValidationException("Selected semester is not the active registration semester.");
        }

        Set<UUID> eligibleBatchCourseIds = new HashSet<>();
        boolean hasBatchCurriculum = false;
        if (student.getBatch() != null && !student.getBatch().isBlank()) {
            var batchCourses = batchSemesterCourseRepository
                    .findBySemesterIdAndBatchCodeAndActiveTrue(activeSemester.getId(), student.getBatch().replaceAll("\\D+", ""));
            hasBatchCurriculum = !batchCourses.isEmpty();
            for (var bsc : batchCourses) {
                eligibleBatchCourseIds.add(bsc.getCourse().getId());
            }
        }

        Set<UUID> seenCourseIds = new HashSet<>();
        List<RegistrationItem> preparedItems = new ArrayList<>();

        for (CourseSelectionItemRequest itemReq : request.getCourses()) {
            if (!seenCourseIds.add(itemReq.getCourseId())) {
                throw new BusinessValidationException("Duplicate course selection is not allowed in the same semester.");
            }

            Course course = courseRepository.findById(itemReq.getCourseId())
                    .orElseThrow(() -> new ResourceNotFoundException("Selected course was not found in the catalog."));

            if (!course.isActive()) {
                throw new BusinessValidationException("Course " + course.getCode() + " is currently inactive.");
            }

            CourseType courseType = CourseType.fromDbValue(itemReq.getCourseType());
            if (courseType == CourseType.GENERAL && hasBatchCurriculum && !eligibleBatchCourseIds.contains(course.getId())) {
                throw new BusinessValidationException(
                        "Course " + course.getCode() + " is not configured as a general curriculum course for Batch " + student.getBatch() + "."
                );
            }

            Section resolvedSection = null;
            UUID validSectionId = parseUuidOrNull(itemReq.getSectionId());
            if (validSectionId != null) {
                Section section = sectionRepository.findById(validSectionId)
                        .orElseThrow(() -> new ResourceNotFoundException("Selected section was not found."));
                if (!section.getCourse().getId().equals(course.getId())) {
                    throw new BusinessValidationException(
                            "Section " + section.getSectionName() + " does not belong to course " + course.getCode() + "."
                    );
                }
                if (!section.getSemester().getId().equals(activeSemester.getId())) {
                    throw new BusinessValidationException(
                            "Section " + section.getSectionName() + " is not offered in " + activeSemester.getDisplayLabel() + "."
                    );
                }
                resolvedSection = section;
            }

            preparedItems.add(new RegistrationItem(course, resolvedSection, courseType));
        }

        // Validate theory/lab pairing and schedule conflicts across selected sections
        List<Section> selectedSections = preparedItems.stream()
                .map(RegistrationItem::getSection)
                .filter(java.util.Objects::nonNull)
                .toList();
        Set<UUID> selectedSectionIds = selectedSections.stream()
                .map(Section::getId)
                .collect(java.util.stream.Collectors.toSet());
        for (Section sec : selectedSections) {
            if (sec.getParentSection() != null && !selectedSectionIds.contains(sec.getParentSection().getId())) {
                throw new BusinessValidationException(
                        "Lab section " + sec.getSectionName() + " must be paired with its parent theory section "
                                + sec.getParentSection().getSectionName() + "."
                );
            }
        }
        for (int i = 0; i < selectedSections.size(); i++) {
            for (int j = i + 1; j < selectedSections.size(); j++) {
                Section a = selectedSections.get(i);
                Section b = selectedSections.get(j);
                if (hasScheduleOverlap(a, b)) {
                    throw new BusinessValidationException(
                            "Schedule conflict detected between " + a.getCourse().getCode() + " (" + a.getSectionName()
                                    + ") and " + b.getCourse().getCode() + " (" + b.getSectionName() + ")."
                    );
                }
            }
        }

        Registration registration = registrationRepository
                .findByStudentIdAndSemesterIdForUpdate(studentId, activeSemester.getId())
                .orElse(null);

        if (registration != null) {
            if (registration.getStatus() == ApplicationStatus.APPROVED) {
                throw new DuplicateApplicationException("Your registration for this semester has already been approved.");
            }
        } else {
            registration = new Registration(student, activeSemester, student.getAdvisor());
        }

        String reference = String.format("REG-%d-%s-%04d",
                activeSemester.getTermYear(),
                activeSemester.getSeason().name().substring(0, 2),
                ThreadLocalRandom.current().nextInt(1000, 10000));

        registration.submitForReview(
                student.getAdvisor(),
                request.getPreviousSection().trim(),
                request.getDesiredSection().trim(),
                Boolean.TRUE.equals(request.getIsPaid()),
                reference,
                preparedItems
        );

        Registration saved = registrationRepository.save(registration);
        auditLogService.log(student.getId(), student.getEmail(), "SUBMIT_REGISTRATION", "registration",
                saved.getId().toString(), null, "Courses: " + preparedItems.size());
        emailNotificationService.sendRegistrationSubmitted(
                student.getEmail(),
                student.getFullName(),
                student.getStudentId(),
                activeSemester.getDisplayLabel(),
                preparedItems.size()
        );
        return registrationMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public RegistrationApplicationResponse withdrawToDraft(UUID studentId, UUID registrationId) {
        requireStudent(studentId);
        Registration registration = registrationRepository.findByIdForUpdate(registrationId)
                .orElseThrow(() -> new ResourceNotFoundException("Registration application not found."));

        if (!registration.isOwnedByStudent(studentId)) {
            throw new UnauthorizedAccessException("You are not authorized to modify another student's application.");
        }
        if (registration.getStatus() == ApplicationStatus.APPROVED) {
            throw new InvalidApplicationStateException(
                    "Approved registrations cannot be withdrawn directly. Contact your academic advisor."
            );
        }

        registration.withdrawToDraft();
        Registration saved = registrationRepository.save(registration);
        auditLogService.log(studentId, saved.getStudent().getEmail(), "WITHDRAW_REGISTRATION", "registration",
                saved.getId().toString(), null, null);
        return registrationMapper.toResponse(saved);
    }

    private Student requireStudent(UUID studentId) {
        return studentRepository.findWithAdvisorById(studentId)
                .orElseThrow(() -> new UnauthorizedAccessException("Only enrolled students can perform this operation."));
    }

    private static UUID parseUuidOrNull(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return UUID.fromString(raw.trim());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private static boolean hasScheduleOverlap(Section a, Section b) {
        if (a.getSchedule() == null || b.getSchedule() == null) {
            return false;
        }
        for (var slotA : a.getSchedule()) {
            for (var slotB : b.getSchedule()) {
                if (slotA.getDay() != null && slotB.getDay() != null
                        && slotA.getDay().trim().equalsIgnoreCase(slotB.getDay().trim())) {
                    String s1 = slotA.getStart_time();
                    String e1 = slotA.getEnd_time();
                    String s2 = slotB.getStart_time();
                    String e2 = slotB.getEnd_time();
                    if (s1 != null && e1 != null && s2 != null && e2 != null
                            && s1.compareTo(e2) < 0 && s2.compareTo(e1) < 0) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
