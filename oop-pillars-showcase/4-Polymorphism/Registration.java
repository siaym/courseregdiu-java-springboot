package com.courseregdiu.registration.entity;

import com.courseregdiu.advisor.entity.Advisor;
import com.courseregdiu.common.exception.InvalidApplicationStateException;
import com.courseregdiu.course.entity.Semester;
import com.courseregdiu.enums.ApplicationStatus;
import com.courseregdiu.enums.UserRole;
import com.courseregdiu.interfaces.OwnableResource;
import com.courseregdiu.interfaces.StatusTransitionable;
import com.courseregdiu.student.entity.Student;
import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Registration aggregate root encapsulating ownership, state transitions, and course items.
 */
@Entity
@Table(
        name = "registrations",
        uniqueConstraints = @UniqueConstraint(name = "uk_registration_student_semester", columnNames = {"student_id", "semester_id"})
)
public class Registration implements OwnableResource, StatusTransitionable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false, updatable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "advisor_id")
    private Advisor advisor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "semester_id", nullable = false, updatable = false)
    private Semester semester;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private ApplicationStatus status = ApplicationStatus.DRAFT;

    @Column(name = "previous_section", length = 30)
    private String previousSection;

    @Column(name = "desired_section", length = 30)
    private String desiredSection;

    @Column(name = "payment_cleared", nullable = false)
    private boolean paymentCleared = false;

    @Column(name = "payment_reference", length = 60)
    private String paymentReference;

    @Column(name = "advisor_notes", length = 1000)
    private String advisorNotes;

    @Column(name = "submitted_at")
    private OffsetDateTime submittedAt;

    @Column(name = "reviewed_at")
    private OffsetDateTime reviewedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    @OneToMany(mappedBy = "registration", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RegistrationItem> items = new ArrayList<>();

    protected Registration() {
    }

    public Registration(Student student, Semester semester, Advisor advisor) {
        this.student = student;
        this.semester = semester;
        this.advisor = advisor;
        this.status = ApplicationStatus.DRAFT;
        OffsetDateTime now = OffsetDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @Override
    public boolean isOwnedByStudent(UUID studentId) {
        return student != null && student.getId().equals(studentId);
    }

    @Override
    public boolean isAccessibleByAdvisor(UUID advisorId) {
        return advisor != null && advisor.getId().equals(advisorId);
    }

    @Override
    public void validateTransition(ApplicationStatus nextStatus, UserRole actor) {
        if (!status.canTransitionTo(nextStatus, actor)) {
            throw new InvalidApplicationStateException(
                    "Invalid status transition from '" + status.getDbValue() + "' to '"
                            + (nextStatus != null ? nextStatus.getDbValue() : "null")
                            + "' for role '" + actor.getDbValue() + "'."
            );
        }
    }

    public void submitForReview(
            Advisor assignedAdvisor,
            String previousSection,
            String desiredSection,
            boolean paymentCleared,
            String paymentReference,
            List<RegistrationItem> newItems
    ) {
        validateTransition(ApplicationStatus.PENDING_ADVISOR, UserRole.STUDENT);
        if (newItems == null || newItems.isEmpty()) {
            throw new InvalidApplicationStateException("At least one course must be selected before submitting.");
        }
        OffsetDateTime now = OffsetDateTime.now();
        this.advisor = assignedAdvisor;
        this.previousSection = previousSection;
        this.desiredSection = desiredSection;
        this.paymentCleared = paymentCleared;
        this.paymentReference = paymentReference;
        this.status = ApplicationStatus.PENDING_ADVISOR;
        this.submittedAt = now;
        this.reviewedAt = null;
        this.advisorNotes = null;
        this.updatedAt = now;

        this.items.clear();
        for (RegistrationItem item : newItems) {
            item.attachToRegistration(this);
            this.items.add(item);
        }
    }

    public void approve(String notes) {
        validateTransition(ApplicationStatus.APPROVED, UserRole.ADVISOR);
        OffsetDateTime now = OffsetDateTime.now();
        this.status = ApplicationStatus.APPROVED;
        this.reviewedAt = now;
        this.advisorNotes = normalizeNotes(notes);
        this.updatedAt = now;
    }

    public void reject(String notes) {
        validateTransition(ApplicationStatus.REJECTED, UserRole.ADVISOR);
        OffsetDateTime now = OffsetDateTime.now();
        this.status = ApplicationStatus.REJECTED;
        this.reviewedAt = now;
        this.advisorNotes = normalizeNotes(notes);
        this.updatedAt = now;
    }

    public void withdrawToDraft() {
        validateTransition(ApplicationStatus.DRAFT, UserRole.STUDENT);
        this.status = ApplicationStatus.DRAFT;
        this.updatedAt = OffsetDateTime.now();
    }

    private static String normalizeNotes(String notes) {
        return (notes == null || notes.isBlank()) ? null : notes.trim();
    }

    public UUID getId() { return id; }
    public Student getStudent() { return student; }
    public Advisor getAdvisor() { return advisor; }
    public Semester getSemester() { return semester; }
    @Override
    public ApplicationStatus getStatus() { return status; }
    public String getPreviousSection() { return previousSection; }
    public String getDesiredSection() { return desiredSection; }
    public boolean isPaymentCleared() { return paymentCleared; }
    public String getPaymentReference() { return paymentReference; }
    public String getAdvisorNotes() { return advisorNotes; }
    public OffsetDateTime getSubmittedAt() { return submittedAt; }
    public OffsetDateTime getReviewedAt() { return reviewedAt; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public List<RegistrationItem> getItems() { return Collections.unmodifiableList(items); }
}
