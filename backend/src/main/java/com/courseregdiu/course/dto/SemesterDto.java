package com.courseregdiu.course.dto;

import java.time.OffsetDateTime;
import java.util.UUID;

public record SemesterDto(
        UUID id,
        Integer year,
        String season,
        String name,
        String label,
        boolean isActive,
        OffsetDateTime registrationStartsAt,
        OffsetDateTime registrationEndsAt
) {
}
