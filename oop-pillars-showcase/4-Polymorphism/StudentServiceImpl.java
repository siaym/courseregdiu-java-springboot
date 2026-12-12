package com.courseregdiu.student.service;

import com.courseregdiu.advisor.entity.Advisor;
import com.courseregdiu.advisor.entity.AdvisorAssignmentRule;
import com.courseregdiu.advisor.repository.AdvisorAssignmentRuleRepository;
import com.courseregdiu.audit.service.AuditLogService;
import com.courseregdiu.auth.dto.UserMeResponse;
import com.courseregdiu.auth.service.AuthenticationServiceImpl;
import com.courseregdiu.common.exception.BusinessValidationException;
import com.courseregdiu.common.exception.UnauthorizedAccessException;
import com.courseregdiu.course.entity.Semester;
import com.courseregdiu.course.repository.DepartmentRepository;
import com.courseregdiu.course.service.CourseService;
import com.courseregdiu.course.service.CourseServiceImpl;
import com.courseregdiu.enums.PaymentStatus;
import com.courseregdiu.enums.UserRole;
import com.courseregdiu.interfaces.DashboardProvider;
import com.courseregdiu.registration.dto.RegistrationApplicationResponse;
import com.courseregdiu.registration.entity.PaymentClearance;
import com.courseregdiu.registration.entity.Registration;
import com.courseregdiu.registration.repository.PaymentClearanceRepository;
import com.courseregdiu.registration.repository.RegistrationRepository;
import com.courseregdiu.registration.service.RegistrationMapper;
import com.courseregdiu.student.dto.AssignedAdvisorSummaryDto;
import com.courseregdiu.student.dto.OnboardingRequest;
import com.courseregdiu.student.dto.StudentDashboardResponse;
import com.courseregdiu.student.entity.Student;
import com.courseregdiu.student.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class StudentServiceImpl implements StudentService, DashboardProvider {

    private static final DateTimeFormatter WINDOW_FMT = DateTimeFormatter.ofPattern("MMM d, yyyy");

    private final StudentRepository studentRepository;
    private final CourseService courseService;
    private final RegistrationRepository registrationRepository;
    private final PaymentClearanceRepository paymentClearanceRepository;
    private final AdvisorAssignmentRuleRepository advisorAssignmentRuleRepository;
    private final DepartmentRepository departmentRepository;
    private final AuditLogService auditLogService;
    private final RegistrationMapper registrationMapper;

    public StudentServiceImpl(
            StudentRepository studentRepository,
            CourseService courseService,
            RegistrationRepository registrationRepository,
            PaymentClearanceRepository paymentClearanceRepository,
            AdvisorAssignmentRuleRepository advisorAssignmentRuleRepository,
            DepartmentRepository departmentRepository,
            AuditLogService auditLogService,
            RegistrationMapper registrationMapper
    ) {
        this.studentRepository = studentRepository;
        this.courseService = courseService;
        this.registrationRepository = registrationRepository;
        this.paymentClearanceRepository = paymentClearanceRepository;
        this.advisorAssignmentRuleRepository = advisorAssignmentRuleRepository;
        this.departmentRepository = departmentRepository;
        this.auditLogService = auditLogService;
        this.registrationMapper = registrationMapper;
    }

    @Override
    public boolean supports(UserRole role) {
        return role == UserRole.STUDENT;
    }

    @Override
    @Transactional(readOnly = true)
    public Object buildDashboard(UUID userId) {
        return getDashboard(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentDashboardResponse getDashboard(UUID studentId) {
        Student student = requireStudent(studentId);
        Semester activeSemester = courseService.requireActiveSemester();

        Registration currentReg = registrationRepository
                .findByStudentIdAndSemesterId(studentId, activeSemester.getId())
                .orElse(null);

        RegistrationApplicationResponse regDto = currentReg != null
                ? registrationMapper.toResponse(currentReg)
                : null;

        PaymentClearance clearance = paymentClearanceRepository
                .findByStudentIdAndSemesterId(studentId, activeSemester.getId())
                .orElse(null);

        boolean paymentCleared = (clearance != null && clearance.getStatus() == PaymentStatus.CLEARED)
                || (currentReg != null && currentReg.isPaymentCleared());
        String paymentReference = (clearance != null && clearance.getReferenceCode() != null)
                ? clearance.getReferenceCode()
                : (currentReg != null ? currentReg.getPaymentReference() : null);

        Advisor advisor = student.getAdvisor();
        AssignedAdvisorSummaryDto advisorSummary = advisor != null
                ? new AssignedAdvisorSummaryDto(
                        advisor.getFullName(),
                        advisor.getDesignation(),
                        advisor.getEmail(),
                        advisor.getPhone(),
                        advisor.getDepartment(),
                        advisor.getRoomNumber(),
                        advisor.getConsultationHours()
                )
                : null;

        String windowLabel = "Schedule pending";
        if (activeSemester.getRegistrationStartsAt() != null && activeSemester.getRegistrationEndsAt() != null) {
            windowLabel = activeSemester.getRegistrationStartsAt().format(WINDOW_FMT)
                    + " – " + activeSemester.getRegistrationEndsAt().format(WINDOW_FMT);
        }

        return new StudentDashboardResponse(
                AuthenticationServiceImpl.toUserMeResponse(student),
                CourseServiceImpl.toSemesterDto(activeSemester),
                windowLabel,
                currentReg != null ? currentReg.getStatus().getDbValue() : "not_submitted",
                paymentCleared,
                paymentReference,
                advisorSummary,
                regDto
        );
    }

    @Override
    @Transactional(readOnly = true)
    public UserMeResponse getProfile(UUID studentId) {
        return AuthenticationServiceImpl.toUserMeResponse(requireStudent(studentId));
    }

    @Override
    @Transactional
    public UserMeResponse updatePhone(UUID studentId, String phone) {
        Student student = requireStudent(studentId);
        student.updatePhone(phone);
        Student saved = studentRepository.save(student);
        return AuthenticationServiceImpl.toUserMeResponse(saved);
    }

    @Override
    @Transactional
    public UserMeResponse completeOnboarding(UUID studentId, OnboardingRequest request) {
        Student student = requireStudent(studentId);
        String trimmedDiuId = request.getDiuId().trim();

        if (student.isOnboardingCompleted()
                && student.getStudentId() != null
                && !student.getStudentId().equalsIgnoreCase(trimmedDiuId)) {
            throw new BusinessValidationException(
                    "Your DIU Student ID is already verified. Contact an administrator to change it."
            );
        }

        String normalizedDept = request.getDepartmentCode() != null
                ? request.getDepartmentCode().trim().toUpperCase()
                : "CSE";
        if (departmentRepository.count() > 0 && departmentRepository.findByCodeIgnoreCase(normalizedDept).isEmpty()) {
            throw new BusinessValidationException("Department '" + normalizedDept + "' does not exist.");
        }

        studentRepository.findByStudentId(trimmedDiuId).ifPresent(existing -> {
            if (!existing.getId().equals(studentId)) {
                throw new BusinessValidationException("DIU Student ID " + trimmedDiuId + " is already registered to another student.");
            }
        });

        String normalizedBatch = request.getBatch().replaceAll("\\D+", "");
        if (normalizedBatch.isEmpty()) {
            normalizedBatch = request.getBatch().trim();
        }
        if (normalizedBatch.length() > 10) {
            normalizedBatch = normalizedBatch.substring(0, 10);
        }

        Advisor resolvedAdvisor = student.getAdvisor();
        if (resolvedAdvisor == null) {
            Comparator<AdvisorAssignmentRule> priorityOrder = Comparator
                    .comparingInt(AdvisorAssignmentRule::getSpecificityRank)
                    .thenComparing(AdvisorAssignmentRule::getCreatedAt, Comparator.reverseOrder());

            Optional<Semester> activeSemOpt = courseService.getActiveSemesterOptional();
            if (activeSemOpt.isPresent()) {
                List<AdvisorAssignmentRule> activeSemRules = advisorAssignmentRuleRepository
                        .findBySemesterIdAndActiveTrueOrderByCreatedAtDesc(activeSemOpt.get().getId())
                        .stream()
                        .sorted(priorityOrder)
                        .toList();
                for (AdvisorAssignmentRule rule : activeSemRules) {
                    if (rule.matchesStudentId(trimmedDiuId, normalizedBatch)) {
                        resolvedAdvisor = rule.getAdvisor();
                        break;
                    }
                }
            }
            // Cross-semester carryover fallback if no active semester or no rule matched in active semester
            if (resolvedAdvisor == null) {
                List<AdvisorAssignmentRule> standingRules = advisorAssignmentRuleRepository
                        .findByActiveTrueOrderByCreatedAtDesc()
                        .stream()
                        .sorted(priorityOrder)
                        .toList();
                for (AdvisorAssignmentRule rule : standingRules) {
                    if (rule.matchesStudentId(trimmedDiuId, normalizedBatch)) {
                        resolvedAdvisor = rule.getAdvisor();
                        break;
                    }
                }
            }
        }

        student.completeOnboarding(
                request.getFullName(),
                trimmedDiuId,
                normalizedBatch,
                normalizedDept,
                resolvedAdvisor
        );
        Student saved = studentRepository.save(student);
        auditLogService.log(saved.getId(), saved.getEmail(), "STUDENT_ONBOARDING", "student",
                saved.getId().toString(), "Completed student onboarding", "DIU ID: " + trimmedDiuId);
        return AuthenticationServiceImpl.toUserMeResponse(saved);
    }

    private Student requireStudent(UUID studentId) {
        return studentRepository.findWithAdvisorById(studentId)
                .orElseThrow(() -> new UnauthorizedAccessException("Student role required."));
    }
}
