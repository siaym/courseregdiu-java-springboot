package com.courseregdiu.user.entity;

import com.courseregdiu.enums.UserRole;
import com.courseregdiu.interfaces.Authenticatable;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Base institutional user entity using JPA JOINED inheritance.
 * Subclasses (Student, Advisor) inherit identity, credentials, and contact behavior.
 */
@Entity
@Table(name = "users")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class BaseUser implements Authenticatable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Column(name = "email", nullable = false, unique = true, length = 255)
    private String email;

    @JsonIgnore
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 20)
    private UserRole role;

    @Column(name = "department", nullable = false, length = 20)
    private String department = "CSE";

    @Column(name = "phone", length = 25)
    private String phone;

    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;

    @Column(name = "onboarding_completed", nullable = false)
    private boolean onboardingCompleted = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    protected BaseUser() {
    }

    protected BaseUser(String fullName, String email, String passwordHash, UserRole role, String department) {
        this.fullName = fullName;
        this.email = normalizeEmail(email);
        this.passwordHash = passwordHash;
        this.role = role;
        this.department = department != null ? department : "CSE";
        OffsetDateTime now = OffsetDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    protected static String normalizeEmail(String rawEmail) {
        return rawEmail == null ? null : rawEmail.trim().toLowerCase();
    }

    @Override
    public UUID getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
        this.updatedAt = OffsetDateTime.now();
    }

    protected void updateIdentity(String fullName, String department) {
        if (fullName != null && !fullName.isBlank()) {
            this.fullName = fullName.trim();
        }
        if (department != null && !department.isBlank()) {
            this.department = department.trim().toUpperCase();
        }
        this.updatedAt = OffsetDateTime.now();
    }

    @Override
    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = normalizeEmail(email);
        this.updatedAt = OffsetDateTime.now();
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void changePasswordHash(String passwordHash) {
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("Password hash cannot be blank.");
        }
        this.passwordHash = passwordHash;
        this.updatedAt = OffsetDateTime.now();
    }

    @Override
    public UserRole getRole() {
        return role;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
        this.updatedAt = OffsetDateTime.now();
    }

    public String getPhone() {
        return phone;
    }

    public void updatePhone(String phone) {
        if (phone != null && !phone.isBlank()) {
            String trimmed = phone.trim();
            if (trimmed.length() < 7 || trimmed.length() > 25) {
                throw new IllegalArgumentException("Phone number must be between 7 and 25 characters.");
            }
            this.phone = trimmed;
        } else {
            this.phone = null;
        }
        this.updatedAt = OffsetDateTime.now();
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }

    public void setAvatarUrl(String avatarUrl) {
        this.avatarUrl = avatarUrl;
    }

    public boolean isOnboardingCompleted() {
        return onboardingCompleted;
    }

    public void setOnboardingCompleted(boolean onboardingCompleted) {
        this.onboardingCompleted = onboardingCompleted;
        this.updatedAt = OffsetDateTime.now();
    }

    @Override
    public boolean isActiveForLogin() {
        return role != null && role.isAcademicDemoRole() && passwordHash != null && !passwordHash.isBlank();
    }
}
