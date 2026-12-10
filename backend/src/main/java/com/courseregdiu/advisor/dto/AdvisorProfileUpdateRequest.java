package com.courseregdiu.advisor.dto;

import jakarta.validation.constraints.Size;

public class AdvisorProfileUpdateRequest {

    @Size(max = 25, message = "Phone number cannot exceed 25 characters.")
    private String phone;

    @Size(max = 40, message = "Room number cannot exceed 40 characters.")
    private String roomNumber;

    @Size(max = 120, message = "Consultation hours cannot exceed 120 characters.")
    private String schedule;

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public String getSchedule() { return schedule; }
    public void setSchedule(String schedule) { this.schedule = schedule; }
}
