package com.courseregdiu.advisor.dto;

import com.courseregdiu.auth.dto.UserMeResponse;
import com.courseregdiu.course.dto.SemesterDto;
import com.courseregdiu.student.dto.AssignedAdvisorSummaryDto;

public record AdvisorDashboardResponse(
        UserMeResponse profile,
        AssignedAdvisorSummaryDto advisorProfile,
        SemesterDto activeSemester,
        int pendingCount,
        int approvedCount,
        int rejectedCount,
        int notAppliedCount,
        int totalAssignedCount
) {
}
