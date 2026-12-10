package com.courseregdiu.advisor.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public record AdviseeStudentDto(
        UUID assignmentId,
        UUID studentId,
        String fullName,
        String diuId,
        String email,
        String batch,
        String departmentCode,
        BigDecimal cgpa,
        Integer completedCredits,
        String phone,
        OffsetDateTime assignedAt,
        String currentRegistrationStatus,
        UUID currentRegistrationId
) {
}
