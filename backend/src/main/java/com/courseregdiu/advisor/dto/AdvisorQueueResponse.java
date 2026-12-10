package com.courseregdiu.advisor.dto;

import com.courseregdiu.auth.dto.UserMeResponse;
import com.courseregdiu.course.dto.SemesterDto;
import com.courseregdiu.registration.dto.RegistrationApplicationResponse;

import java.util.List;

public record AdvisorQueueResponse(
        UserMeResponse advisor,
        List<SemesterDto> semesters,
        SemesterDto selectedSemester,
        int pendingCount,
        int approvedCount,
        int rejectedCount,
        int notAppliedCount,
        int totalAssignedCount,
        List<RegistrationApplicationResponse> pending,
        List<RegistrationApplicationResponse> approved,
        List<RegistrationApplicationResponse> rejected,
        List<AdviseeStudentDto> notApplied
) {
}
