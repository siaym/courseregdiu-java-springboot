package com.courseregdiu.auth.entity;

import com.courseregdiu.user.entity.BaseUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "authorized_emails")
public class AuthorizedEmail {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private BaseUser user;

    @Column(name = "email", nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "email_type", nullable = false, length = 40)
    private String emailType = "alternative_personal";

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "reason", length = 500)
    private String reason;

    @Column(name = "authorized_by")
    private UUID authorizedBy;

    @Column(name = "authorized_at", nullable = false)
    private OffsetDateTime authorizedAt = OffsetDateTime.now();

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    protected AuthorizedEmail() {
    }

    public AuthorizedEmail(BaseUser user, String email, String emailType, String reason, UUID authorizedBy) {
        this.user = user;
        this.email = email.trim().toLowerCase();
        this.emailType = emailType != null ? emailType : "alternative_personal";
        this.reason = reason;
        this.authorizedBy = authorizedBy;
        this.active = true;
        OffsetDateTime now = OffsetDateTime.now();
        this.authorizedAt = now;
        this.createdAt = now;
    }

    public UUID getId() { return id; }
    public BaseUser getUser() { return user; }
    public String getEmail() { return email; }
    public String getEmailType() { return emailType; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public String getReason() { return reason; }
    public UUID getAuthorizedBy() { return authorizedBy; }
    public OffsetDateTime getAuthorizedAt() { return authorizedAt; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
