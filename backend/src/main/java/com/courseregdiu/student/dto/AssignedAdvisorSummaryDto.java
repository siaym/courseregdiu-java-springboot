package com.courseregdiu.student.dto;

public record AssignedAdvisorSummaryDto(
        String fullName,
        String designation,
        String email,
        String phone,
        String departmentCode,
        String roomNumber,
        String schedule
) {
}
