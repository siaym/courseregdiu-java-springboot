package com.courseregdiu.registration.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.UUID;

public class CourseSelectionItemRequest {

    @NotNull(message = "Course ID is required.")
    private UUID courseId;

    private String sectionId;

    @Pattern(regexp = "^(general|retake)$", message = "Course type must be 'general' or 'retake'.")
    private String courseType = "general";

    public UUID getCourseId() { return courseId; }
    public void setCourseId(UUID courseId) { this.courseId = courseId; }
    public String getSectionId() { return sectionId; }
    public void setSectionId(String sectionId) { this.sectionId = sectionId; }
    public String getCourseType() { return courseType; }
    public void setCourseType(String courseType) { this.courseType = courseType; }
}
