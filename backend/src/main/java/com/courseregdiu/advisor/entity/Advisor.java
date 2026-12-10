package com.courseregdiu.advisor.entity;

import com.courseregdiu.enums.UserRole;
import com.courseregdiu.user.entity.BaseUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

/**
 * Faculty Advisor domain entity inheriting from BaseUser.
 */
@Entity
@Table(name = "advisors")
@PrimaryKeyJoinColumn(name = "id")
public class Advisor extends BaseUser {

    @Column(name = "faculty_id", nullable = false, unique = true, length = 30)
    private String facultyId;

    @Column(name = "designation", length = 120)
    private String designation;

    @Column(name = "room_number", length = 40)
    private String roomNumber;

    @Column(name = "consultation_hours", length = 120)
    private String consultationHours;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    protected Advisor() {
        super();
    }

    public Advisor(
            String fullName,
            String email,
            String passwordHash,
            String department,
            String facultyId,
            String designation,
            String roomNumber,
            String consultationHours
    ) {
        super(fullName, email, passwordHash, UserRole.ADVISOR, department);
        this.facultyId = facultyId;
        this.designation = designation;
        this.roomNumber = roomNumber;
        this.consultationHours = consultationHours;
    }

    public String getFacultyId() { return facultyId; }
    public String getDesignation() { return designation; }
    public String getRoomNumber() { return roomNumber; }
    public String getConsultationHours() { return consultationHours; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public void updateAdvisorAdmin(String fullName, String department, String designation, String roomNumber, String consultationHours, String phone, Boolean active) {
        if (fullName != null && !fullName.isBlank()) setFullName(fullName.trim());
        if (department != null && !department.isBlank()) setDepartment(department.trim().toUpperCase());
        if (designation != null) this.designation = designation.trim();
        if (roomNumber != null) this.roomNumber = roomNumber.trim();
        if (consultationHours != null) this.consultationHours = consultationHours.trim();
        if (phone != null) updatePhone(phone);
        if (active != null) this.active = active;
    }

    public void updateConsultationDetails(String phone, String roomNumber, String consultationHours) {
        updatePhone(phone);
        this.roomNumber = (roomNumber == null || roomNumber.isBlank()) ? null : roomNumber.trim();
        this.consultationHours = (consultationHours == null || consultationHours.isBlank()) ? null : consultationHours.trim();
    }
}
