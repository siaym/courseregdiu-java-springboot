package com.courseregdiu.course.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CourseDto(
        UUID id,
        String code,
        String title,
        BigDecimal credits,
        String departmentCode,
        String category,
        BigDecimal theoryCredits,
        BigDecimal labCredits,
        String specializationGroup,
        String description,
        boolean eligibleForBatch,
        List<SectionDto> sections
) {
}
