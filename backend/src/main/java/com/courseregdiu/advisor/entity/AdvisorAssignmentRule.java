package com.courseregdiu.advisor.entity;

import com.courseregdiu.advisor.service.StudentIdRangeParser;
import com.courseregdiu.course.entity.Semester;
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
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "advisor_assignment_rules")
public class AdvisorAssignmentRule {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "advisor_id", nullable = false)
    private Advisor advisor;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "semester_id", nullable = false)
    private Semester semester;

    @Column(name = "batch_code", nullable = false, length = 30)
    private String batchCode;

    @Column(name = "raw_expression", nullable = false, length = 500)
    private String rawExpression;

    @Column(name = "id_prefix", length = 40)
    private String idPrefix;

    @Column(name = "start_suffix")
    private Integer startSuffix;

    @Column(name = "end_suffix")
    private Integer endSuffix;

    @Column(name = "parsed_ranges_json", length = 2000)
    private String parsedRangesJson;

    @Column(name = "individual_ids", length = 1000)
    private String individualIds;

    @Column(name = "is_all_in_batch", nullable = false)
    private boolean allInBatch = false;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    protected AdvisorAssignmentRule() {
    }

    public AdvisorAssignmentRule(
            Advisor advisor,
            Semester semester,
            String batchCode,
            String rawExpression,
            String idPrefix,
            Integer startSuffix,
            Integer endSuffix,
            String individualIds,
            boolean allInBatch
    ) {
        this(advisor, semester, batchCode, rawExpression, idPrefix, startSuffix, endSuffix, null, individualIds, allInBatch);
    }

    public AdvisorAssignmentRule(
            Advisor advisor,
            Semester semester,
            String batchCode,
            String rawExpression,
            String idPrefix,
            Integer startSuffix,
            Integer endSuffix,
            String parsedRangesJson,
            String individualIds,
            boolean allInBatch
    ) {
        this.advisor = advisor;
        this.semester = semester;
        this.batchCode = batchCode;
        this.rawExpression = rawExpression;
        this.idPrefix = idPrefix;
        this.startSuffix = startSuffix;
        this.endSuffix = endSuffix;
        this.parsedRangesJson = parsedRangesJson;
        this.individualIds = individualIds;
        this.allInBatch = allInBatch;
        this.active = true;
        this.createdAt = OffsetDateTime.now();
    }

    /**
     * Specificity rank: individual_student (1) > id_range (2) > entire_batch (3).
     */
    public int getSpecificityRank() {
        if (allInBatch) {
            return 3;
        }
        List<StudentIdRangeParser.RangeSegment> segments = StudentIdRangeParser.deserializeSegments(parsedRangesJson);
        if (!segments.isEmpty() || (idPrefix != null && startSuffix != null && endSuffix != null)) {
            return 2;
        }
        return 1;
    }

    public boolean matchesStudentId(String studentId, String studentBatch) {
        if (!active || advisor == null || !advisor.isActive()
                || studentBatch == null || !studentBatch.equalsIgnoreCase(batchCode)) {
            return false;
        }
        if (allInBatch) {
            return true;
        }
        if (studentId == null || studentId.isBlank()) {
            return false;
        }
        String trimmed = studentId.trim();
        if (individualIds != null && !individualIds.isBlank()) {
            for (String token : individualIds.split(",")) {
                if (token.trim().equalsIgnoreCase(trimmed)) {
                    return true;
                }
            }
        }
        List<StudentIdRangeParser.RangeSegment> segments = StudentIdRangeParser.deserializeSegments(parsedRangesJson);
        if (!segments.isEmpty()) {
            for (StudentIdRangeParser.RangeSegment seg : segments) {
                if (seg.matches(trimmed)) {
                    return true;
                }
            }
            return false;
        }
        if (idPrefix != null && startSuffix != null && endSuffix != null && trimmed.startsWith(idPrefix)) {
            String suffixStr = trimmed.substring(idPrefix.length());
            try {
                int val = Integer.parseInt(suffixStr);
                return val >= startSuffix && val <= endSuffix;
            } catch (NumberFormatException ignored) {
                return false;
            }
        }
        return false;
    }

    public void updateRule(
            String batchCode,
            String rawExpression,
            String idPrefix,
            Integer startSuffix,
            Integer endSuffix,
            String parsedRangesJson,
            String individualIds,
            boolean allInBatch
    ) {
        this.batchCode = batchCode;
        this.rawExpression = rawExpression;
        this.idPrefix = idPrefix;
        this.startSuffix = startSuffix;
        this.endSuffix = endSuffix;
        this.parsedRangesJson = parsedRangesJson;
        this.individualIds = individualIds;
        this.allInBatch = allInBatch;
    }

    public UUID getId() { return id; }
    public Advisor getAdvisor() { return advisor; }
    public Semester getSemester() { return semester; }
    public String getBatchCode() { return batchCode; }
    public String getRawExpression() { return rawExpression; }
    public String getIdPrefix() { return idPrefix; }
    public Integer getStartSuffix() { return startSuffix; }
    public Integer getEndSuffix() { return endSuffix; }
    public String getParsedRangesJson() { return parsedRangesJson; }
    public String getIndividualIds() { return individualIds; }
    public boolean isAllInBatch() { return allInBatch; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
