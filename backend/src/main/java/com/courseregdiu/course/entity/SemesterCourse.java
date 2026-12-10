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
        name = "semester_courses",
        uniqueConstraints = @UniqueConstraint(name = "uk_semester_course", columnNames = {"semester_id", "course_id"})
)
public class SemesterCourse {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "semester_id", nullable = false)
    private Semester semester;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(name = "is_offered", nullable = false)
    private boolean offered = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    protected SemesterCourse() {
    }

    public SemesterCourse(Semester semester, Course course, boolean offered) {
        this.semester = semester;
        this.course = course;
        this.offered = offered;
        this.createdAt = OffsetDateTime.now();
    }

    public UUID getId() { return id; }
    public Semester getSemester() { return semester; }
    public Course getCourse() { return course; }
    public boolean isOffered() { return offered; }
    public void setOffered(boolean offered) { this.offered = offered; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
