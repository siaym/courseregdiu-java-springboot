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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(
        name = "sections",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_section_course_semester_name",
                columnNames = {"course_id", "semester_id", "section_name"}
        )
)
public class Section {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "semester_id", nullable = false)
    private Semester semester;

    @Column(name = "section_name", nullable = false, length = 20)
    private String sectionName;

    @Column(name = "capacity", nullable = false)
    private Integer capacity = 40;

    @Column(name = "enrolled_count", nullable = false)
    private Integer enrolledCount = 0;

    @Column(name = "room", length = 40)
    private String room;

    @Column(name = "instructor_name", length = 120)
    private String instructorName;

    @Column(name = "section_type", nullable = false, length = 20)
    private String sectionType = "THEORY";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_section_id")
    private Section parentSection;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "schedule", nullable = false)
    private List<ScheduleSlot> schedule = new ArrayList<>();

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    protected Section() {
    }

    public Section(
            Course course,
            Semester semester,
            String sectionName,
            Integer capacity,
            Integer enrolledCount,
            String room,
            String instructorName,
            List<ScheduleSlot> schedule
    ) {
        this.course = course;
        this.semester = semester;
        this.sectionName = sectionName;
        this.capacity = capacity != null ? capacity : 40;
        this.enrolledCount = enrolledCount != null ? enrolledCount : 0;
        this.room = room;
        this.instructorName = instructorName;
        this.schedule = schedule != null ? schedule : new ArrayList<>();
        this.createdAt = OffsetDateTime.now();
    }

    public boolean hasCapacityForApproval() {
        return enrolledCount < capacity;
    }

    public void incrementEnrolledCount() {
        if (enrolledCount >= capacity) {
            throw new com.courseregdiu.common.exception.InvalidApplicationStateException(
                    "Section " + sectionName + " has reached full capacity (" + enrolledCount + "/" + capacity + ")."
            );
        }
        this.enrolledCount = this.enrolledCount + 1;
    }

    public void decrementEnrolledCount() {
        if (this.enrolledCount > 0) {
            this.enrolledCount = this.enrolledCount - 1;
        }
    }

    public UUID getId() { return id; }
    public Course getCourse() { return course; }
    public Semester getSemester() { return semester; }
    public String getSectionName() { return sectionName; }
    public Integer getCapacity() { return capacity; }
    public Integer getEnrolledCount() { return enrolledCount; }
    public String getRoom() { return room; }
    public String getInstructorName() { return instructorName; }
    public String getSectionType() { return sectionType; }
    public Section getParentSection() { return parentSection; }
    public List<ScheduleSlot> getSchedule() { return schedule; }
    public OffsetDateTime getCreatedAt() { return createdAt; }

    public void updateSection(
            String sectionName,
            Integer capacity,
            String room,
            String instructorName,
            String sectionType,
            Section parentSection,
            List<ScheduleSlot> schedule
    ) {
        if (sectionName != null && !sectionName.isBlank()) this.sectionName = sectionName.trim();
        if (capacity != null && capacity > 0) this.capacity = capacity;
        if (room != null) this.room = room.trim();
        if (instructorName != null) this.instructorName = instructorName.trim();
        if (sectionType != null && !sectionType.isBlank()) this.sectionType = sectionType.trim().toUpperCase();
        this.parentSection = parentSection;
        if (schedule != null) this.schedule = schedule;
    }
}
