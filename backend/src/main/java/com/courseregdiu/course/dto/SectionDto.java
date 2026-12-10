package com.courseregdiu.course.dto;

import com.courseregdiu.course.entity.ScheduleSlot;
import java.util.List;
import java.util.UUID;

public record SectionDto(
        UUID id,
        UUID courseId,
        UUID semesterId,
        String sectionName,
        Integer capacity,
        Integer enrolledCount,
        String room,
        String instructorName,
        List<ScheduleSlot> schedule
) {
}
