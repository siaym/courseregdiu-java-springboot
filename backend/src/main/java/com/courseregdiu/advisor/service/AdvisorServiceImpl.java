package com.courseregdiu.advisor.service;

import com.courseregdiu.advisor.dto.AdviseeStudentDto;
import com.courseregdiu.advisor.dto.AdvisorDashboardResponse;
import com.courseregdiu.advisor.dto.AdvisorProfileUpdateRequest;
import com.courseregdiu.advisor.dto.AdvisorQueueResponse;
import com.courseregdiu.advisor.entity.Advisor;
import com.courseregdiu.advisor.repository.AdvisorRepository;
import com.courseregdiu.auth.service.AuthenticationServiceImpl;
import com.courseregdiu.common.exception.ResourceNotFoundException;
import com.courseregdiu.common.exception.UnauthorizedAccessException;
import com.courseregdiu.course.dto.SemesterDto;
import com.courseregdiu.course.entity.Semester;
import com.courseregdiu.course.repository.SemesterRepository;
import com.courseregdiu.course.service.CourseService;
import com.courseregdiu.course.service.CourseServiceImpl;
import com.courseregdiu.enums.ApplicationStatus;
import com.courseregdiu.enums.UserRole;
import com.courseregdiu.interfaces.DashboardProvider;
import com.courseregdiu.registration.dto.RegistrationApplicationResponse;
import com.courseregdiu.registration.entity.Registration;
import com.courseregdiu.registration.repository.RegistrationRepository;
import com.courseregdiu.registration.service.RegistrationMapper;
import com.courseregdiu.student.dto.AssignedAdvisorSummaryDto;
import com.courseregdiu.student.entity.Student;
import com.courseregdiu.student.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class AdvisorServiceImpl implements AdvisorService, DashboardProvider {

    private final AdvisorRepository advisorRepository;
    private final StudentRepository studentRepository;
    private final SemesterRepository semesterRepository;
    private final CourseService courseService;
    private final RegistrationRepository registrationRepository;
    private final RegistrationMapper registrationMapper;

    public AdvisorServiceImpl(
            AdvisorRepository advisorRepository,
            StudentRepository studentRepository,
            SemesterRepository semesterRepository,
            CourseService courseService,
            RegistrationRepository registrationRepository,
            RegistrationMapper registrationMapper
    ) {
        this.advisorRepository = advisorRepository;
        this.studentRepository = studentRepository;
        this.semesterRepository = semesterRepository;
        this.courseService = courseService;
        this.registrationRepository = registrationRepository;
        this.registrationMapper = registrationMapper;
    }

    @Override
    public boolean supports(UserRole role) {
        return role == UserRole.ADVISOR;
    }

    @Override
    @Transactional(readOnly = true)
    public Object buildDashboard(UUID userId) {
        return getDashboard(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public AdvisorDashboardResponse getDashboard(UUID advisorUserId) {
        Advisor advisor = requireAdvisor(advisorUserId);
        Semester activeSemester = courseService.requireActiveSemester();
        AdvisorQueueResponse queue = getApplicationQueue(advisorUserId, activeSemester.getId());
        return new AdvisorDashboardResponse(
                AuthenticationServiceImpl.toUserMeResponse(advisor),
                getAdvisorProfile(advisorUserId),
                CourseServiceImpl.toSemesterDto(activeSemester),
                queue.pendingCount(),
                queue.approvedCount(),
                queue.rejectedCount(),
                queue.notAppliedCount(),
                queue.totalAssignedCount()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public AdvisorQueueResponse getApplicationQueue(UUID advisorUserId, UUID semesterId) {
        Advisor advisor = requireAdvisor(advisorUserId);
        List<Semester> allSemesters = semesterRepository.findAllByOrderByActiveDescTermYearDesc();
        Semester selectedSemester = semesterId != null
                ? allSemesters.stream().filter(s -> s.getId().equals(semesterId)).findFirst()
                        .orElseThrow(() -> new ResourceNotFoundException("Semester not found."))
                : allSemesters.stream().filter(Semester::isActive).findFirst()
                        .orElseThrow(() -> new ResourceNotFoundException("No active semester found."));

        List<Student> assignedStudents = studentRepository.findByAdvisorIdOrderByStudentIdAsc(advisorUserId);
        List<Registration> registrations = registrationRepository
                .findBySemesterIdAndAdvisorId(selectedSemester.getId(), advisorUserId);

        Map<UUID, Registration> regByStudentId = new HashMap<>();
        for (Registration reg : registrations) {
            regByStudentId.put(reg.getStudent().getId(), reg);
        }

        List<RegistrationApplicationResponse> pending = new ArrayList<>();
        List<RegistrationApplicationResponse> approved = new ArrayList<>();
        List<RegistrationApplicationResponse> rejected = new ArrayList<>();
        List<AdviseeStudentDto> notApplied = new ArrayList<>();

        for (Student student : assignedStudents) {
            Registration reg = regByStudentId.get(student.getId());
            if (reg == null || reg.getStatus() == ApplicationStatus.DRAFT) {
                notApplied.add(toAdviseeDto(student, reg));
            } else if (reg.getStatus() == ApplicationStatus.PENDING_ADVISOR) {
                pending.add(registrationMapper.toResponse(reg));
            } else if (reg.getStatus() == ApplicationStatus.APPROVED) {
                approved.add(registrationMapper.toResponse(reg));
            } else if (reg.getStatus() == ApplicationStatus.REJECTED) {
                rejected.add(registrationMapper.toResponse(reg));
            }
        }

        List<SemesterDto> semesterDtos = allSemesters.stream().map(CourseServiceImpl::toSemesterDto).toList();
        return new AdvisorQueueResponse(
                AuthenticationServiceImpl.toUserMeResponse(advisor),
                semesterDtos,
                CourseServiceImpl.toSemesterDto(selectedSemester),
                pending.size(),
                approved.size(),
                rejected.size(),
                notApplied.size(),
                assignedStudents.size(),
                pending,
                approved,
                rejected,
                notApplied
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdviseeStudentDto> getAssignedStudents(UUID advisorUserId, UUID semesterId) {
        requireAdvisor(advisorUserId);
        UUID targetSemesterId = semesterId != null ? semesterId : courseService.requireActiveSemester().getId();
        List<Student> assignedStudents = studentRepository.findByAdvisorIdOrderByStudentIdAsc(advisorUserId);
        List<Registration> registrations = registrationRepository
                .findBySemesterIdAndAdvisorId(targetSemesterId, advisorUserId);

        Map<UUID, Registration> regMap = new HashMap<>();
        for (Registration reg : registrations) {
            regMap.put(reg.getStudent().getId(), reg);
        }

        List<AdviseeStudentDto> result = new ArrayList<>();
        for (Student student : assignedStudents) {
            result.add(toAdviseeDto(student, regMap.get(student.getId())));
        }
        return result;
    }

    @Override
    @Transactional(readOnly = true)
    public AssignedAdvisorSummaryDto getAdvisorProfile(UUID advisorUserId) {
        Advisor advisor = requireAdvisor(advisorUserId);
        return toAdvisorSummary(advisor);
    }

    @Override
    @Transactional
    public AssignedAdvisorSummaryDto updateAdvisorProfile(UUID advisorUserId, AdvisorProfileUpdateRequest request) {
        Advisor advisor = requireAdvisor(advisorUserId);
        advisor.updateConsultationDetails(request.getPhone(), request.getRoomNumber(), request.getSchedule());
        Advisor saved = advisorRepository.save(advisor);
        return toAdvisorSummary(saved);
    }

    private static AssignedAdvisorSummaryDto toAdvisorSummary(Advisor advisor) {
        return new AssignedAdvisorSummaryDto(
                advisor.getFullName(),
                advisor.getDesignation(),
                advisor.getEmail(),
                advisor.getPhone(),
                advisor.getDepartment(),
                advisor.getRoomNumber(),
                advisor.getConsultationHours()
        );
    }

    private Advisor requireAdvisor(UUID advisorUserId) {
        return advisorRepository.findById(advisorUserId)
                .orElseThrow(() -> new UnauthorizedAccessException("Advisor role required."));
    }

    private static AdviseeStudentDto toAdviseeDto(Student student, Registration reg) {
        return new AdviseeStudentDto(
                student.getId(),
                student.getId(),
                student.getFullName(),
                student.getStudentId(),
                student.getEmail(),
                student.getBatch(),
                student.getDepartment(),
                student.getCgpa(),
                student.getCompletedCredits(),
                student.getPhone(),
                student.getCreatedAt(),
                reg != null ? reg.getStatus().getDbValue() : "not_submitted",
                reg != null ? reg.getId() : null
        );
    }
}
