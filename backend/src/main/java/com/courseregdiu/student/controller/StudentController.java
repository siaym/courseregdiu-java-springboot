package com.courseregdiu.student.controller;

import com.courseregdiu.auth.dto.UserMeResponse;
import com.courseregdiu.common.response.ApiResponse;
import com.courseregdiu.registration.dto.RegistrationApplicationResponse;
import com.courseregdiu.registration.dto.SubmitRegistrationRequest;
import com.courseregdiu.registration.service.RegistrationService;
import com.courseregdiu.security.AuthenticatedUser;
import com.courseregdiu.security.SecurityUtils;
import com.courseregdiu.student.dto.OnboardingRequest;
import com.courseregdiu.student.dto.StudentDashboardResponse;
import com.courseregdiu.student.dto.UpdatePhoneRequest;
import com.courseregdiu.student.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    private final StudentService studentService;
    private final RegistrationService registrationService;

    public StudentController(StudentService studentService, RegistrationService registrationService) {
        this.studentService = studentService;
        this.registrationService = registrationService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<StudentDashboardResponse>> getDashboard() {
        AuthenticatedUser user = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(studentService.getDashboard(user.getId())));
    }

    @GetMapping("/profile")
    public ResponseEntity<ApiResponse<UserMeResponse>> getProfile() {
        AuthenticatedUser user = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(studentService.getProfile(user.getId())));
    }

    @PatchMapping("/profile/phone")
    public ResponseEntity<ApiResponse<UserMeResponse>> updatePhone(@Valid @RequestBody UpdatePhoneRequest request) {
        AuthenticatedUser user = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Phone number updated.", studentService.updatePhone(user.getId(), request.getPhone())));
    }

    @PostMapping("/onboarding")
    public ResponseEntity<ApiResponse<UserMeResponse>> completeOnboarding(@Valid @RequestBody OnboardingRequest request) {
        AuthenticatedUser user = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Onboarding completed.", studentService.completeOnboarding(user.getId(), request)));
    }

    @GetMapping("/applications")
    public ResponseEntity<ApiResponse<List<RegistrationApplicationResponse>>> getApplications() {
        AuthenticatedUser user = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(registrationService.getStudentApplications(user.getId())));
    }

    @GetMapping("/applications/{id}")
    public ResponseEntity<ApiResponse<RegistrationApplicationResponse>> getApplicationById(@PathVariable UUID id) {
        AuthenticatedUser user = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(registrationService.getStudentApplicationById(user.getId(), id)));
    }

    @PostMapping("/applications")
    public ResponseEntity<ApiResponse<RegistrationApplicationResponse>> submitApplication(
            @Valid @RequestBody SubmitRegistrationRequest request
    ) {
        AuthenticatedUser user = SecurityUtils.requireCurrentUser();
        RegistrationApplicationResponse created = registrationService.submitApplication(user.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Registration application submitted for advisor review.", created));
    }

    @PatchMapping("/applications/{id}/withdraw")
    public ResponseEntity<ApiResponse<RegistrationApplicationResponse>> withdrawApplication(@PathVariable UUID id) {
        AuthenticatedUser user = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(
                "Registration application returned to draft.",
                registrationService.withdrawToDraft(user.getId(), id)
        ));
    }
}
