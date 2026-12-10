package com.courseregdiu.course.entity;

import com.courseregdiu.enums.SemesterSeason;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "semesters")
public class Semester {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    @Column(name = "name", nullable = false, length = 80)
    private String name;

    @Column(name = "term_year", nullable = false)
    private Integer termYear;

    @Enumerated(EnumType.STRING)
    @Column(name = "season", nullable = false, length = 20)
    private SemesterSeason season;

    @Column(name = "is_active", nullable = false)
    private boolean active = false;

    @Column(name = "is_archived", nullable = false)
    private boolean archived = false;

    @Column(name = "registration_starts_at")
    private OffsetDateTime registrationStartsAt;

    @Column(name = "registration_ends_at")
    private OffsetDateTime registrationEndsAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    protected Semester() {
    }

    public Semester(String code, String name, Integer termYear, SemesterSeason season, boolean active) {
        this.code = code;
        this.name = name;
        this.termYear = termYear;
        this.season = season;
        this.active = active;
        this.createdAt = OffsetDateTime.now();
    }

    public String getDisplayLabel() {
        return name != null && !name.isBlank() ? name : season.name() + " " + termYear;
    }

    public UUID getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public Integer getTermYear() { return termYear; }
    public SemesterSeason getSeason() { return season; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public boolean isArchived() { return archived; }
    public void setArchived(boolean archived) { this.archived = archived; }
    public OffsetDateTime getRegistrationStartsAt() { return registrationStartsAt; }
    public void setRegistrationStartsAt(OffsetDateTime registrationStartsAt) { this.registrationStartsAt = registrationStartsAt; }
    public OffsetDateTime getRegistrationEndsAt() { return registrationEndsAt; }
    public void setRegistrationEndsAt(OffsetDateTime registrationEndsAt) { this.registrationEndsAt = registrationEndsAt; }
    public OffsetDateTime getCreatedAt() { return createdAt; }

    public void updateWindow(String name, OffsetDateTime startsAt, OffsetDateTime endsAt) {
        if (name != null && !name.isBlank()) this.name = name.trim();
        this.registrationStartsAt = startsAt;
        this.registrationEndsAt = endsAt;
    }
}
