package com.courseregdiu.course.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "specialization_offerings",
        uniqueConstraints = @UniqueConstraint(name = "uk_spec_offering", columnNames = {"semester_id", "specialization_group"})
)
public class SpecializationOffering {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "semester_id", nullable = false)
    private Semester semester;

    @Column(name = "specialization_group", nullable = false, length = 80)
    private String specializationGroup;

    @Column(name = "is_offered", nullable = false)
    private boolean offered = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    protected SpecializationOffering() {
    }

    public SpecializationOffering(Semester semester, String specializationGroup, boolean offered) {
        this.semester = semester;
        this.specializationGroup = specializationGroup.trim();
        this.offered = offered;
        this.createdAt = OffsetDateTime.now();
    }

    public UUID getId() { return id; }
    public Semester getSemester() { return semester; }
    public String getSpecializationGroup() { return specializationGroup; }
    public boolean isOffered() { return offered; }
    public void setOffered(boolean offered) { this.offered = offered; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
