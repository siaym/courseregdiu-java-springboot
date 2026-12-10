package com.courseregdiu.registration.dto;

import jakarta.validation.constraints.Size;

public class ReviewDecisionRequest {

    @Size(max = 1000, message = "Advisor notes cannot exceed 1000 characters.")
    private String notes;

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
