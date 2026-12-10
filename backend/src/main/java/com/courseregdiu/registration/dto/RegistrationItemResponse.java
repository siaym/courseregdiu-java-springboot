package com.courseregdiu.registration.dto;

import com.courseregdiu.course.entity.ScheduleSlot;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record RegistrationItemResponse(
        UUID itemId,
        UUID courseId,
        String courseCode,
        String courseTitle,
        BigDecimal credits,
        String category,
        UUID sectionId,
        String sectionName,
        String room,
        String instructorName,
        List<ScheduleSlot> schedule,
        String courseType,
        String itemStatus
) {
}
