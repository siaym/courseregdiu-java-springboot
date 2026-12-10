package com.courseregdiu.registration.service;

import com.courseregdiu.advisor.entity.Advisor;
import com.courseregdiu.advisor.repository.AdvisorRepository;
import com.courseregdiu.audit.service.AuditLogService;
import com.courseregdiu.common.exception.InvalidApplicationStateException;
import com.courseregdiu.common.exception.ResourceNotFoundException;
import com.courseregdiu.common.exception.UnauthorizedAccessException;
import com.courseregdiu.course.entity.Section;
import com.courseregdiu.course.repository.SectionRepository;
import com.courseregdiu.enums.ApplicationStatus;
import com.courseregdiu.notification.service.EmailNotificationService;
import com.courseregdiu.registration.dto.RegistrationApplicationResponse;
import com.courseregdiu.registration.entity.Registration;
import com.courseregdiu.registration.entity.RegistrationItem;
import com.courseregdiu.registration.repository.RegistrationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class ApplicationReviewServiceImpl implements ApplicationReviewService {

    private final RegistrationRepository registrationRepository;
    private final AdvisorRepository advisorRepository;
    private final SectionRepository sectionRepository;
    private final EmailNotificationService emailNotificationService;
    private final AuditLogService auditLogService;
    private final RegistrationMapper registrationMapper;

    public ApplicationReviewServiceImpl(
            RegistrationRepository registrationRepository,
            AdvisorRepository advisorRepository,
            SectionRepository sectionRepository,
            EmailNotificationService emailNotificationService,
            AuditLogService auditLogService,
            RegistrationMapper registrationMapper
    ) {
        this.registrationRepository = registrationRepository;
        this.advisorRepository = advisorRepository;
        this.sectionRepository = sectionRepository;
        this.emailNotificationService = emailNotificationService;
        this.auditLogService = auditLogService;
        this.registrationMapper = registrationMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public RegistrationApplicationResponse getApplicationForAdvisor(UUID advisorUserId, UUID registrationId) {
        Advisor advisor = requireAdvisor(advisorUserId);
        Registration registration = registrationRepository.findWithDetailsById(registrationId)
                .orElseThrow(() -> new ResourceNotFoundException("Registration application not found."));

        verifyAdvisorOwnership(advisor, registration);
        return registrationMapper.toResponse(registration);
    }

    @Override
    @Transactional
    public RegistrationApplicationResponse approveApplication(UUID advisorUserId, UUID registrationId, String notes) {
        Advisor advisor = requireAdvisor(advisorUserId);
        Registration registration = registrationRepository.findByIdForUpdate(registrationId)
                .orElseThrow(() -> new ResourceNotFoundException("Registration application not found."));

        verifyAdvisorOwnership(advisor, registration);

        List<UUID> sectionIds = registration.getItems().stream()
                .filter(item -> !"dropped".equalsIgnoreCase(item.getStatus()))
                .map(RegistrationItem::getSection)
                .filter(Objects::nonNull)
                .map(Section::getId)
                .distinct()
                .sorted()
                .toList();

        if (!sectionIds.isEmpty()) {
            List<Section> sections = sectionRepository.findAllByIdInForUpdate(sectionIds);
            for (Section section : sections) {
                if (!section.getSemester().getId().equals(registration.getSemester().getId())) {
                    throw new InvalidApplicationStateException(
                            "Section " + section.getSectionName() + " does not belong to the registration semester."
                    );
                }
                if (!section.hasCapacityForApproval()) {
                    throw new InvalidApplicationStateException(
                            "Section " + section.getSectionName() + " exceeds capacity ("
                                    + section.getEnrolledCount() + "/" + section.getCapacity() + ")."
                    );
                }
                section.incrementEnrolledCount();
            }
            sectionRepository.saveAll(sections);
        }

        registration.approve(notes);
        Registration saved = registrationRepository.save(registration);
        auditLogService.log(advisor.getId(), advisor.getEmail(), "APPROVE_REGISTRATION", "registration",
                saved.getId().toString(), notes, null);
        emailNotificationService.sendAdvisorDecision(
                saved.getStudent().getEmail(),
                saved.getStudent().getFullName(),
                saved.getStudent().getStudentId(),
                advisor.getFullName(),
                saved.getSemester().getDisplayLabel(),
                "approved",
                notes,
                saved.getItems()
        );
        return registrationMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public RegistrationApplicationResponse rejectApplication(UUID advisorUserId, UUID registrationId, String notes) {
        Advisor advisor = requireAdvisor(advisorUserId);
        Registration registration = registrationRepository.findByIdForUpdate(registrationId)
                .orElseThrow(() -> new ResourceNotFoundException("Registration application not found."));

        verifyAdvisorOwnership(advisor, registration);

        registration.reject(notes);
        Registration saved = registrationRepository.save(registration);
        auditLogService.log(advisor.getId(), advisor.getEmail(), "REJECT_REGISTRATION", "registration",
                saved.getId().toString(), notes, null);
        emailNotificationService.sendAdvisorDecision(
                saved.getStudent().getEmail(),
                saved.getStudent().getFullName(),
                saved.getStudent().getStudentId(),
                advisor.getFullName(),
                saved.getSemester().getDisplayLabel(),
                "rejected",
                notes,
                saved.getItems()
        );
        return registrationMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public RegistrationApplicationResponse reassignSection(UUID advisorUserId, UUID registrationId, UUID itemId, UUID newSectionId) {
        Advisor advisor = requireAdvisor(advisorUserId);
        Registration registration = registrationRepository.findByIdForUpdate(registrationId)
                .orElseThrow(() -> new ResourceNotFoundException("Registration application not found."));

        verifyAdvisorOwnership(advisor, registration);

        if (registration.getStatus() != ApplicationStatus.PENDING_ADVISOR) {
            throw new InvalidApplicationStateException("Sections can only be reassigned while the application is pending review.");
        }

        RegistrationItem targetItem = registration.getItems().stream()
                .filter(it -> it.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Registration course item not found."));

        Section newSection = sectionRepository.findById(newSectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Target section not found."));

        if (!newSection.getCourse().getId().equals(targetItem.getCourse().getId())) {
            throw new InvalidApplicationStateException("Target section does not belong to the selected course.");
        }
        if (!newSection.getSemester().getId().equals(registration.getSemester().getId())) {
            throw new InvalidApplicationStateException("Target section does not belong to the registration semester.");
        }
        if (!newSection.hasCapacityForApproval()) {
            throw new InvalidApplicationStateException("Target section is already at full capacity.");
        }

        targetItem.reassignSection(newSection);
        Registration saved = registrationRepository.save(registration);
        return registrationMapper.toResponse(saved);
    }

    private Advisor requireAdvisor(UUID advisorUserId) {
        return advisorRepository.findById(advisorUserId)
                .orElseThrow(() -> new UnauthorizedAccessException("Only academic advisors can perform this operation."));
    }

    private void verifyAdvisorOwnership(Advisor advisor, Registration registration) {
        boolean ownsViaRegistration = registration.isAccessibleByAdvisor(advisor.getId());
        boolean ownsViaStudent = registration.getStudent() != null
                && registration.getStudent().getAdvisor() != null
                && registration.getStudent().getAdvisor().getId().equals(advisor.getId());

        if (!ownsViaRegistration && !ownsViaStudent) {
            throw new UnauthorizedAccessException(
                    "Forbidden: You are not assigned as the academic advisor for this student's application."
            );
        }
    }
}
