package com.courseregdiu.student.entity;

import com.courseregdiu.advisor.entity.Advisor;
import com.courseregdiu.enums.UserRole;
import com.courseregdiu.user.entity.BaseUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/**
 * Student domain entity inheriting from BaseUser and composed with an assigned Advisor.
 */
@Entity
@Table(name = "students")
@PrimaryKeyJoinColumn(name = "id")
public class Student extends BaseUser {

    @Column(name = "student_id", nullable = false, unique = true, length = 30)
    private String studentId;

    @Column(name = "batch", nullable = false, length = 10)
    private String batch;

    @Column(name = "cgpa", precision = 3, scale = 2)
    private BigDecimal cgpa = BigDecimal.ZERO;

    @Column(name = "completed_credits")
    private Integer completedCredits = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "advisor_id")
    private Advisor advisor;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    protected Student() {
        super();
    }

    public Student(
            String fullName,
            String email,
            String passwordHash,
            String department,
            String studentId,
            String batch,
            BigDecimal cgpa,
            Integer completedCredits,
            Advisor advisor
    ) {
        super(fullName, email, passwordHash, UserRole.STUDENT, department);
        this.studentId = studentId;
        this.batch = batch;
        this.cgpa = cgpa != null ? cgpa : BigDecimal.ZERO;
        this.completedCredits = completedCredits != null ? completedCredits : 0;
        this.advisor = advisor;
    }

    public String getStudentId() { return studentId; }
    public String getBatch() { return batch; }
    public BigDecimal getCgpa() { return cgpa; }
    public Integer getCompletedCredits() { return completedCredits; }
    public Advisor getAdvisor() { return advisor; }
    public boolean isActive() { return active; }
    public void assignAdvisor(Advisor advisor) { this.advisor = advisor; }

    @Override
    public boolean isActiveForLogin() {
        return active;
    }

    public void updateStudentAdmin(
            String fullName,
            String studentId,
            String batch,
            String department,
            String phone,
            Boolean active
    ) {
        updateIdentity(fullName, department);
        if (studentId != null && !studentId.isBlank()) this.studentId = studentId.trim();
        if (batch != null && !batch.isBlank()) this.batch = batch.trim();
        if (phone != null) updatePhone(phone);
        if (active != null) this.active = active;
    }

    public void completeOnboarding(String fullName, String studentId, String batch, String department, Advisor advisor) {
        if (fullName != null && !fullName.isBlank()) {
            setFullName(fullName.trim());
        }
        this.studentId = studentId.trim();
        this.batch = batch.trim();
        if (department != null && !department.isBlank()) {
            setDepartment(department.trim().toUpperCase());
        }
        if (advisor != null) {
            this.advisor = advisor;
        }
        setOnboardingCompleted(true);
    }
}
