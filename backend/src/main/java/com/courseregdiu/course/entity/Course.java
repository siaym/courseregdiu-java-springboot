package com.courseregdiu.course.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "credits", nullable = false, precision = 3, scale = 1)
    private BigDecimal credits;

    @Column(name = "department", nullable = false, length = 20)
    private String department = "CSE";

    @Column(name = "category", nullable = false, length = 40)
    private String category = "Core";

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "theory_credits", precision = 3, scale = 1)
    private BigDecimal theoryCredits;

    @Column(name = "lab_credits", precision = 3, scale = 1)
    private BigDecimal labCredits;

    @Column(name = "prerequisite_codes", length = 300)
    private String prerequisiteCodes;

    @Column(name = "specialization_group", length = 80)
    private String specializationGroup;

    @Column(name = "variant", length = 40)
    private String variant;

    @Column(name = "course_level")
    private Integer level;

    @Column(name = "syllabus_url", length = 500)
    private String syllabusUrl;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    protected Course() {
    }

    public Course(String code, String title, BigDecimal credits, String department, String category, String description) {
        this.code = code;
        this.title = title;
        this.credits = credits;
        this.department = department;
        this.category = category != null ? category : "Core";
        this.description = description;
        this.active = true;
        this.createdAt = OffsetDateTime.now();
    }

    public UUID getId() { return id; }
    public String getCode() { return code; }
    public String getTitle() { return title; }
    public BigDecimal getCredits() { return credits; }
    public String getDepartment() { return department; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public BigDecimal getTheoryCredits() { return theoryCredits; }
    public BigDecimal getLabCredits() { return labCredits; }
    public String getPrerequisiteCodes() { return prerequisiteCodes; }
    public String getSpecializationGroup() { return specializationGroup; }
    public String getVariant() { return variant; }
    public Integer getLevel() { return level; }
    public String getSyllabusUrl() { return syllabusUrl; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public OffsetDateTime getCreatedAt() { return createdAt; }

    public void updateCurriculumDetails(
            BigDecimal theoryCredits,
            BigDecimal labCredits,
            String prerequisiteCodes,
            String specializationGroup,
            String variant,
            Integer level,
            String syllabusUrl
    ) {
        this.theoryCredits = theoryCredits;
        this.labCredits = labCredits;
        this.prerequisiteCodes = prerequisiteCodes != null && !prerequisiteCodes.isBlank() ? prerequisiteCodes.trim() : null;
        this.specializationGroup = specializationGroup != null && !specializationGroup.isBlank() ? specializationGroup.trim() : null;
        this.variant = variant != null && !variant.isBlank() ? variant.trim() : null;
        this.level = level;
        this.syllabusUrl = syllabusUrl != null && !syllabusUrl.isBlank() ? syllabusUrl.trim() : null;
    }

    public void updateCourse(String title, BigDecimal credits, String department, String category, String description, Boolean active) {
        if (title != null && !title.isBlank()) this.title = title.trim();
        if (credits != null) this.credits = credits;
        if (department != null && !department.isBlank()) this.department = department.trim().toUpperCase();
        if (category != null && !category.isBlank()) this.category = category.trim();
        if (description != null) this.description = description.trim();
        if (active != null) this.active = active;
    }
}
