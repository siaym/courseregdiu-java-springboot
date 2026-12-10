package com.courseregdiu.registration.entity;

import com.courseregdiu.course.entity.Semester;
import com.courseregdiu.enums.PaymentStatus;
import com.courseregdiu.student.entity.Student;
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
import jakarta.persistence.UniqueConstraint;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "payment_clearances",
        uniqueConstraints = @UniqueConstraint(name = "uk_payment_student_semester", columnNames = {"student_id", "semester_id"})
)
public class PaymentClearance {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "semester_id", nullable = false)
    private Semester semester;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private PaymentStatus status = PaymentStatus.AWAITING_VERIFICATION;

    @Column(name = "cleared_amount", precision = 10, scale = 2)
    private BigDecimal clearedAmount;

    @Column(name = "reference_code", length = 80)
    private String referenceCode;

    @Column(name = "notes", length = 500)
    private String notes;

    @Column(name = "verified_by")
    private UUID verifiedBy;

    @Column(name = "verified_at")
    private OffsetDateTime verifiedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt = OffsetDateTime.now();

    protected PaymentClearance() {
    }

    public PaymentClearance(Student student, Semester semester, PaymentStatus status, String referenceCode, String notes, UUID verifiedBy) {
        this.student = student;
        this.semester = semester;
        this.status = status != null ? status : PaymentStatus.AWAITING_VERIFICATION;
        this.referenceCode = referenceCode;
        this.notes = notes;
        this.verifiedBy = verifiedBy;
        OffsetDateTime now = OffsetDateTime.now();
        if (this.status == PaymentStatus.CLEARED) {
            this.verifiedAt = now;
        }
        this.createdAt = now;
        this.updatedAt = now;
    }

    public void updateClearance(PaymentStatus status, String referenceCode, String notes, UUID verifiedBy) {
        this.status = status;
        this.referenceCode = referenceCode;
        this.notes = notes;
        this.verifiedBy = verifiedBy;
        this.verifiedAt = status == PaymentStatus.CLEARED ? OffsetDateTime.now() : null;
        this.updatedAt = OffsetDateTime.now();
    }

    public UUID getId() { return id; }
    public Student getStudent() { return student; }
    public Semester getSemester() { return semester; }
    public PaymentStatus getStatus() { return status; }
    public BigDecimal getClearedAmount() { return clearedAmount; }
    public String getReferenceCode() { return referenceCode; }
    public String getNotes() { return notes; }
    public UUID getVerifiedBy() { return verifiedBy; }
    public OffsetDateTime getVerifiedAt() { return verifiedAt; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
}
