package com.courseregdiu.registration.service;

import com.courseregdiu.registration.dto.RegistrationApplicationResponse;

import java.util.UUID;

/**
 * Abstraction for advisor review, approval, and rejection of student applications.
 */
public interface ApplicationReviewService {
    RegistrationApplicationResponse getApplicationForAdvisor(UUID advisorUserId, UUID registrationId);
    RegistrationApplicationResponse approveApplication(UUID advisorUserId, UUID registrationId, String notes);
    RegistrationApplicationResponse rejectApplication(UUID advisorUserId, UUID registrationId, String notes);
    RegistrationApplicationResponse reassignSection(UUID advisorUserId, UUID registrationId, UUID itemId, UUID newSectionId);
}
