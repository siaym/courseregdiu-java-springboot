package com.courseregdiu.student.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class OnboardingRequest {

    @NotBlank(message = "Full name is required.")
    @Size(min = 2, max = 120, message = "Full name must be between 2 and 120 characters.")
    private String fullName;

    @NotBlank(message = "DIU Student ID is required.")
    @Pattern(regexp = "^\\d{3}-\\d{2}-\\d{3,6}$", message = "DIU Student ID must match format 222-15-5001.")
    private String diuId;

    @NotBlank(message = "Batch is required.")
    @Size(max = 10, message = "Batch cannot exceed 10 characters.")
    private String batch;

    @NotBlank(message = "Department code is required.")
    @Size(max = 20, message = "Department code cannot exceed 20 characters.")
    private String departmentCode = "CSE";

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getDiuId() { return diuId; }
    public void setDiuId(String diuId) { this.diuId = diuId; }
    public String getBatch() { return batch; }
    public void setBatch(String batch) { this.batch = batch; }
    public String getDepartmentCode() { return departmentCode; }
    public void setDepartmentCode(String departmentCode) { this.departmentCode = departmentCode; }
}
