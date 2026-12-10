package com.courseregdiu.auth.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record UserMeResponse(
        UUID id,
        String diuId,
        String fullName,
        String email,
        String role,
        String departmentCode,
        String batch,
        BigDecimal cgpa,
        Integer completedCredits,
        String phone,
        String avatarUrl,
        boolean onboardingCompleted
) {
}
