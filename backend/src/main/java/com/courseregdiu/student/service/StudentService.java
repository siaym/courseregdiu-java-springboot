package com.courseregdiu.student.service;

import com.courseregdiu.auth.dto.UserMeResponse;
import com.courseregdiu.student.dto.OnboardingRequest;
import com.courseregdiu.student.dto.StudentDashboardResponse;

import java.util.UUID;

/**
 * Abstraction for student dashboard, onboarding, and profile operations.
 */
public interface StudentService {
    StudentDashboardResponse getDashboard(UUID studentId);
    UserMeResponse getProfile(UUID studentId);
    UserMeResponse updatePhone(UUID studentId, String phone);
    UserMeResponse completeOnboarding(UUID studentId, OnboardingRequest request);
}
