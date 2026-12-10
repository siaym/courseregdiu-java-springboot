package com.courseregdiu.advisor.controller;

import com.courseregdiu.advisor.dto.AdviseeStudentDto;
import com.courseregdiu.advisor.dto.AdvisorDashboardResponse;
import com.courseregdiu.advisor.dto.AdvisorProfileUpdateRequest;
import com.courseregdiu.advisor.dto.AdvisorQueueResponse;
import com.courseregdiu.advisor.service.AdvisorService;
import com.courseregdiu.common.response.ApiResponse;
import com.courseregdiu.registration.dto.ReassignSectionRequest;
import com.courseregdiu.registration.dto.RegistrationApplicationResponse;
import com.courseregdiu.registration.dto.ReviewDecisionRequest;
import com.courseregdiu.registration.service.ApplicationReviewService;
import com.courseregdiu.security.AuthenticatedUser;
import com.courseregdiu.security.SecurityUtils;
import com.courseregdiu.student.dto.AssignedAdvisorSummaryDto;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/advisor")
public class AdvisorController {

    private final AdvisorService advisorService;
    private final ApplicationReviewService applicationReviewService;

    public AdvisorController(AdvisorService advisorService, ApplicationReviewService applicationReviewService) {
        this.advisorService = advisorService;
        this.applicationReviewService = applicationReviewService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<AdvisorDashboardResponse>> getDashboard() {
        AuthenticatedUser user = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(advisorService.getDashboard(user.getId())));
    }

    @GetMapping("/applications")
    public ResponseEntity<ApiResponse<AdvisorQueueResponse>> getApplications(
            @RequestParam(required = false) UUID semesterId
    ) {
        AuthenticatedUser user = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(advisorService.getApplicationQueue(user.getId(), semesterId)));
    }

    @GetMapping("/applications/{id}")
    public ResponseEntity<ApiResponse<RegistrationApplicationResponse>> getApplicationById(@PathVariable UUID id) {
        AuthenticatedUser user = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(applicationReviewService.getApplicationForAdvisor(user.getId(), id)));
    }

    @PatchMapping("/applications/{id}/approve")
    public ResponseEntity<ApiResponse<RegistrationApplicationResponse>> approveApplication(
            @PathVariable UUID id,
            @Valid @RequestBody(required = false) ReviewDecisionRequest request
    ) {
        AuthenticatedUser user = SecurityUtils.requireCurrentUser();
        String notes = request != null ? request.getNotes() : null;
        return ResponseEntity.ok(ApiResponse.ok(
                "Registration application approved.",
                applicationReviewService.approveApplication(user.getId(), id, notes)
        ));
    }

    @PatchMapping("/applications/{id}/reject")
    public ResponseEntity<ApiResponse<RegistrationApplicationResponse>> rejectApplication(
            @PathVariable UUID id,
            @Valid @RequestBody(required = false) ReviewDecisionRequest request
    ) {
        AuthenticatedUser user = SecurityUtils.requireCurrentUser();
        String notes = request != null ? request.getNotes() : null;
        return ResponseEntity.ok(ApiResponse.ok(
                "Registration application rejected and returned to student for revision.",
                applicationReviewService.rejectApplication(user.getId(), id, notes)
        ));
    }

    @GetMapping("/students")
    public ResponseEntity<ApiResponse<List<AdviseeStudentDto>>> getAssignedStudents(
            @RequestParam(required = false) UUID semesterId
    ) {
        AuthenticatedUser user = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(advisorService.getAssignedStudents(user.getId(), semesterId)));
    }

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<AssignedAdvisorSummaryDto>> getProfile() {
        AuthenticatedUser user = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(advisorService.getAdvisorProfile(user.getId())));
    }

    @PatchMapping("/profile")
    public ResponseEntity<ApiResponse<AssignedAdvisorSummaryDto>> updateProfile(
            @Valid @RequestBody AdvisorProfileUpdateRequest request
    ) {
        AuthenticatedUser user = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(
                "Advisor profile updated.",
                advisorService.updateAdvisorProfile(user.getId(), request)
        ));
    }

    @PatchMapping("/applications/{id}/sections")
    public ResponseEntity<ApiResponse<RegistrationApplicationResponse>> reassignSection(
            @PathVariable UUID id,
            @Valid @RequestBody ReassignSectionRequest request
    ) {
        AuthenticatedUser user = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(
                "Section reassigned successfully.",
                applicationReviewService.reassignSection(user.getId(), id, request.getItemId(), request.getNewSectionId())
        ));
    }
}
