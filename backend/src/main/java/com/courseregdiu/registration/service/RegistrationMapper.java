package com.courseregdiu.registration.service;

import com.courseregdiu.course.entity.Course;
import com.courseregdiu.course.entity.Section;
import com.courseregdiu.course.entity.Semester;
import com.courseregdiu.enums.CourseType;
import com.courseregdiu.registration.dto.RegistrationApplicationResponse;
import com.courseregdiu.registration.dto.RegistrationItemResponse;
import com.courseregdiu.registration.entity.Registration;
import com.courseregdiu.registration.entity.RegistrationItem;
import com.courseregdiu.student.entity.Student;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * Maps Registration aggregates to API response DTOs without exposing JPA entities.
 */
@Component
public class RegistrationMapper {

    public RegistrationApplicationResponse toResponse(Registration reg) {
        Student student = reg.getStudent();
        Semester semester = reg.getSemester();

        List<RegistrationItemResponse> itemDtos = reg.getItems().stream()
                .map(item -> toItemResponse(item, reg))
                .toList();

        BigDecimal totalCredits = itemDtos.stream()
                .map(RegistrationItemResponse::credits)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        int generalCount = (int) itemDtos.stream()
                .filter(i -> CourseType.GENERAL.getDbValue().equals(i.courseType()))
                .count();
        int retakeCount = (int) itemDtos.stream()
                .filter(i -> CourseType.RETAKE.getDbValue().equals(i.courseType()))
                .count();

        return new RegistrationApplicationResponse(
                reg.getId(),
                student != null ? student.getId() : null,
                student != null ? student.getFullName() : "Student",
                student != null ? student.getStudentId() : null,
                student != null ? student.getEmail() : null,
                student != null ? student.getBatch() : null,
                student != null ? student.getDepartment() : null,
                student != null ? student.getCgpa() : null,
                student != null ? student.getCompletedCredits() : null,
                semester != null ? semester.getId() : null,
                semester != null ? semester.getDisplayLabel() : "Unknown Semester",
                reg.getStatus().getDbValue(),
                reg.getPreviousSection(),
                reg.getDesiredSection(),
                reg.isPaymentCleared(),
                reg.getPaymentReference(),
                reg.getAdvisor() != null ? reg.getAdvisor().getId() : null,
                reg.getSubmittedAt(),
                reg.getReviewedAt(),
                reg.getAdvisorNotes(),
                totalCredits,
                generalCount,
                retakeCount,
                itemDtos
        );
    }

    private RegistrationItemResponse toItemResponse(RegistrationItem item, Registration reg) {
        Course course = item.getCourse();
        Section section = item.getSection();
        String sectionName = section != null
                ? section.getSectionName()
                : (reg.getDesiredSection() != null ? reg.getDesiredSection() : "TBD");

        return new RegistrationItemResponse(
                item.getId(),
                course.getId(),
                course.getCode(),
                course.getTitle(),
                course.getCredits(),
                course.getCategory(),
                section != null ? section.getId() : null,
                sectionName,
                section != null ? section.getRoom() : null,
                section != null ? section.getInstructorName() : null,
                section != null ? section.getSchedule() : List.of(),
                item.getCourseType() != null ? item.getCourseType().getDbValue() : CourseType.GENERAL.getDbValue(),
                item.getStatus()
        );
    }
}
