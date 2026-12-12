package com.courseregdiu.registration.service;

import com.courseregdiu.registration.dto.RegistrationApplicationResponse;
import com.courseregdiu.registration.dto.SubmitRegistrationRequest;

import java.util.List;
import java.util.UUID;

/**
 * Abstraction for student registration application submission and lifecycle queries.
 */
public interface RegistrationService {
    List<RegistrationApplicationResponse> getStudentApplications(UUID studentId);
    RegistrationApplicationResponse getStudentApplicationById(UUID studentId, UUID registrationId);
    RegistrationApplicationResponse submitApplication(UUID studentId, SubmitRegistrationRequest request);
    RegistrationApplicationResponse withdrawToDraft(UUID studentId, UUID registrationId);
}
