package com.courseregdiu.student.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UpdatePhoneRequest {

    @NotBlank(message = "Phone number is required.")
    @Size(min = 7, max = 20, message = "Phone number must be between 7 and 20 characters.")
    @Pattern(regexp = "^[+\\d\\s\\-()]+$", message = "Please enter a valid contact phone number.")
    private String phone;

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
