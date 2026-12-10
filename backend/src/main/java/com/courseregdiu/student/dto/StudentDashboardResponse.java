package com.courseregdiu.student.dto;

import com.courseregdiu.auth.dto.UserMeResponse;
import com.courseregdiu.course.dto.SemesterDto;
import com.courseregdiu.registration.dto.RegistrationApplicationResponse;

public record StudentDashboardResponse(
        UserMeResponse profile,
        SemesterDto activeSemester,
        String registrationWindowLabel,
        String registrationStatus,
        boolean paymentCleared,
        String paymentReference,
        AssignedAdvisorSummaryDto assignedAdvisor,
        RegistrationApplicationResponse currentRegistration
) {
}
