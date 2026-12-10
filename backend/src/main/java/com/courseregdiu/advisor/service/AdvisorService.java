package com.courseregdiu.advisor.service;

import com.courseregdiu.advisor.dto.AdviseeStudentDto;
import com.courseregdiu.advisor.dto.AdvisorDashboardResponse;
import com.courseregdiu.advisor.dto.AdvisorProfileUpdateRequest;
import com.courseregdiu.advisor.dto.AdvisorQueueResponse;
import com.courseregdiu.student.dto.AssignedAdvisorSummaryDto;

import java.util.List;
import java.util.UUID;

/**
 * Abstraction for advisor dashboard, application queue, and advisee roster operations.
 */
public interface AdvisorService {
    AdvisorDashboardResponse getDashboard(UUID advisorUserId);
    AdvisorQueueResponse getApplicationQueue(UUID advisorUserId, UUID semesterId);
    List<AdviseeStudentDto> getAssignedStudents(UUID advisorUserId, UUID semesterId);
    AssignedAdvisorSummaryDto getAdvisorProfile(UUID advisorUserId);
    AssignedAdvisorSummaryDto updateAdvisorProfile(UUID advisorUserId, AdvisorProfileUpdateRequest request);
}
