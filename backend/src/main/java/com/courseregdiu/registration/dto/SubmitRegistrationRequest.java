package com.courseregdiu.registration.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public class SubmitRegistrationRequest {

    private UUID semesterId;

    @NotBlank(message = "Previous section is required.")
    @Size(max = 30, message = "Previous section cannot exceed 30 characters.")
    private String previousSection;

    @NotBlank(message = "Desired section is required.")
    @Size(max = 30, message = "Desired section cannot exceed 30 characters.")
    private String desiredSection;

    @NotNull(message = "Payment declaration (Paid / Unpaid) is required.")
    private Boolean isPaid;

    @NotEmpty(message = "Select at least 1 course to submit.")
    @Size(max = 20, message = "Cannot exceed 20 courses in a single registration.")
    @Valid
    private List<CourseSelectionItemRequest> courses;

    public UUID getSemesterId() { return semesterId; }
    public void setSemesterId(UUID semesterId) { this.semesterId = semesterId; }
    public String getPreviousSection() { return previousSection; }
    public void setPreviousSection(String previousSection) { this.previousSection = previousSection; }
    public String getDesiredSection() { return desiredSection; }
    public void setDesiredSection(String desiredSection) { this.desiredSection = desiredSection; }
    public Boolean getIsPaid() { return isPaid; }
    public void setIsPaid(Boolean isPaid) { this.isPaid = isPaid; }
    public List<CourseSelectionItemRequest> getCourses() { return courses; }
    public void setCourses(List<CourseSelectionItemRequest> courses) { this.courses = courses; }
}
