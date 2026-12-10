package com.courseregdiu.admin.entity;

import com.courseregdiu.enums.UserRole;
import com.courseregdiu.user.entity.BaseUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

/**
 * Registrar / System Administrator entity inheriting from BaseUser.
 */
@Entity
@Table(name = "admins")
@PrimaryKeyJoinColumn(name = "id")
public class Admin extends BaseUser {

    @Column(name = "admin_code", nullable = false, unique = true, length = 30)
    private String adminCode;

    @Column(name = "title", length = 120)
    private String title = "Registrar Administrator";

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    protected Admin() {
        super();
    }

    public Admin(String fullName, String email, String passwordHash, String department, String adminCode, String title) {
        super(fullName, email, passwordHash, UserRole.ADMIN, department);
        this.adminCode = adminCode;
        if (title != null && !title.isBlank()) {
            this.title = title;
        }
        this.active = true;
    }

    @Override
    public boolean isActiveForLogin() {
        return active;
    }

    public void updateAdmin(String fullName, String department, String title, Boolean active) {
        updateIdentity(fullName, department);
        if (title != null && !title.isBlank()) {
            this.title = title.trim();
        }
        if (active != null) {
            this.active = active;
        }
    }

    public String getAdminCode() { return adminCode; }
    public String getTitle() { return title; }
    public boolean isActive() { return active; }
}
