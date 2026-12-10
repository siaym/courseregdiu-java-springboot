package com.courseregdiu.registration.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record RegistrationApplicationResponse(
        UUID id,
        UUID studentId,
        String studentName,
        String studentDiuId,
        String studentEmail,
        String studentBatch,
        String studentDepartment,
        BigDecimal studentCgpa,
        Integer studentCompletedCredits,
        UUID semesterId,
        String semesterLabel,
        String status,
        String previousSection,
        String desiredSection,
        boolean paymentCleared,
        String paymentReference,
        UUID advisorId,
        OffsetDateTime submittedAt,
        OffsetDateTime reviewedAt,
        String advisorNotes,
        BigDecimal totalCredits,
        int generalCourseCount,
        int retakeCourseCount,
        List<RegistrationItemResponse> items
) {
}
