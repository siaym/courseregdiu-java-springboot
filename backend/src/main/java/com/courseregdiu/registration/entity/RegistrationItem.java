package com.courseregdiu.registration.entity;

import com.courseregdiu.course.entity.Course;
import com.courseregdiu.course.entity.Section;
import com.courseregdiu.enums.CourseType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "registration_items")
public class RegistrationItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "registration_id", nullable = false)
    private Registration registration;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "section_id")
    private Section section;

    @Enumerated(EnumType.STRING)
    @Column(name = "course_type", nullable = false, length = 20)
    private CourseType courseType = CourseType.GENERAL;

    @Column(name = "status", nullable = false, length = 20)
    private String status = "enrolled";

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    protected RegistrationItem() {
    }

    public RegistrationItem(Course course, Section section, CourseType courseType) {
        this.course = course;
        this.section = section;
        this.courseType = courseType != null ? courseType : CourseType.GENERAL;
        this.status = "enrolled";
        this.createdAt = OffsetDateTime.now();
    }

    void attachToRegistration(Registration registration) {
        this.registration = registration;
    }

    public void reassignSection(Section newSection) {
        this.section = newSection;
    }

    public UUID getId() { return id; }
    public Registration getRegistration() { return registration; }
    public Course getCourse() { return course; }
    public Section getSection() { return section; }
    public CourseType getCourseType() { return courseType; }
    public String getStatus() { return status; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
