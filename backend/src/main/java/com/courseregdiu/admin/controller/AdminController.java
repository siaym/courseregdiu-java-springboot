package com.courseregdiu.admin.controller;

import com.courseregdiu.admin.service.AdminService;
import com.courseregdiu.audit.entity.AuditLog;
import com.courseregdiu.common.response.ApiResponse;
import com.courseregdiu.course.dto.CourseDto;
import com.courseregdiu.course.dto.SectionDto;
import com.courseregdiu.course.dto.SemesterDto;
import com.courseregdiu.registration.dto.RegistrationApplicationResponse;
import com.courseregdiu.security.AuthenticatedUser;
import com.courseregdiu.security.SecurityUtils;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDashboard() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getDashboardStats()));
    }

    @GetMapping("/audit")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getAuditLogs() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAuditLogs()));
    }

    @GetMapping("/audit/paged")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAuditLogsPaged(
            @RequestParam(required = false) String action,
            @RequestParam(required = false) String entityType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size
    ) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAuditLogsPaged(action, entityType, page, size)));
    }

    // --- Admins ---
    @GetMapping("/admins")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAdmins() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAllAdmins()));
    }

    @PostMapping("/admins")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createAdmin(@RequestBody Map<String, Object> body) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Admin created.", adminService.createAdmin(body, admin.getId(), admin.getEmail())));
    }

    @PatchMapping("/admins/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateAdmin(@PathVariable UUID id, @RequestBody Map<String, Object> body) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Admin updated.", adminService.updateAdmin(id, body, admin.getId(), admin.getEmail())));
    }

    // --- Advisors ---
    @GetMapping("/advisors")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAdvisors() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAllAdvisors()));
    }

    @PostMapping("/advisors")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createAdvisor(@RequestBody Map<String, Object> body) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Advisor created.", adminService.createAdvisor(body, admin.getId(), admin.getEmail())));
    }

    @PatchMapping("/advisors/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateAdvisor(@PathVariable UUID id, @RequestBody Map<String, Object> body) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Advisor updated.", adminService.updateAdvisor(id, body, admin.getId(), admin.getEmail())));
    }

    // --- Students & Assignment Rules ---
    @GetMapping("/students")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getStudents() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAllStudents()));
    }

    @PostMapping("/students")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createStudent(@RequestBody Map<String, Object> body) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Student created.", adminService.createStudent(body, admin.getId(), admin.getEmail())));
    }

    @PatchMapping("/students/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateStudent(@PathVariable UUID id, @RequestBody Map<String, Object> body) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Student updated.", adminService.updateStudent(id, body, admin.getId(), admin.getEmail())));
    }

    @PostMapping("/assignments/reassign")
    public ResponseEntity<ApiResponse<Map<String, Object>>> reassignAdvisor(@RequestBody Map<String, String> body) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok(
                "Student advisor updated.",
                adminService.reassignStudentAdvisor(
                        UUID.fromString(body.get("studentId")),
                        UUID.fromString(body.get("advisorId")),
                        admin.getId(),
                        admin.getEmail()
                )
        ));
    }

    @GetMapping("/assignments/rules")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getRules(@RequestParam(required = false) UUID semesterId) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAssignmentRules(semesterId)));
    }

    @PostMapping("/assignments/rules")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createRule(@RequestBody Map<String, Object> body) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Assignment rule created.", adminService.createAssignmentRule(body, admin.getId(), admin.getEmail())));
    }

    @PatchMapping("/assignments/rules/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateRule(@PathVariable UUID id, @RequestBody Map<String, Object> body) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Assignment rule updated.", adminService.updateAssignmentRule(id, body, admin.getId(), admin.getEmail())));
    }

    @DeleteMapping("/assignments/rules/{id}")
    public ResponseEntity<ApiResponse<Map<String, String>>> deleteRule(@PathVariable UUID id) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        adminService.deleteAssignmentRule(id, admin.getId(), admin.getEmail());
        return ResponseEntity.ok(ApiResponse.ok("Rule deleted.", Map.of("id", id.toString())));
    }

    @PostMapping("/import/roster")
    public ResponseEntity<ApiResponse<Map<String, Object>>> importRoster(@RequestBody Map<String, Object> body) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Roster imported.", adminService.importRoster(body, admin.getId(), admin.getEmail())));
    }

    // --- Departments ---
    @GetMapping("/departments")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getDepartments() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getDepartments()));
    }

    @PostMapping("/departments")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createDepartment(@RequestBody Map<String, Object> body) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Department created.", adminService.createDepartment(body, admin.getId(), admin.getEmail())));
    }

    @PatchMapping("/departments/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateDepartment(@PathVariable UUID id, @RequestBody Map<String, Object> body) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Department updated.", adminService.updateDepartment(id, body, admin.getId(), admin.getEmail())));
    }

    @DeleteMapping("/departments/{id}")
    public ResponseEntity<ApiResponse<Map<String, String>>> deleteDepartment(@PathVariable UUID id) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        adminService.deleteDepartment(id, admin.getId(), admin.getEmail());
        return ResponseEntity.ok(ApiResponse.ok("Department deleted.", Map.of("id", id.toString())));
    }

    // --- Semesters ---
    @GetMapping("/semesters")
    public ResponseEntity<ApiResponse<List<SemesterDto>>> getSemesters() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getSemesters()));
    }

    @PostMapping("/semesters")
    public ResponseEntity<ApiResponse<SemesterDto>> createSemester(@RequestBody Map<String, Object> body) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Semester created.", adminService.createSemester(body, admin.getId(), admin.getEmail())));
    }

    @PatchMapping("/semesters/{id}/activate")
    public ResponseEntity<ApiResponse<SemesterDto>> activateSemester(@PathVariable UUID id) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Semester activated.", adminService.activateSemester(id, admin.getId(), admin.getEmail())));
    }

    @PatchMapping("/semesters/{id}/archive")
    public ResponseEntity<ApiResponse<SemesterDto>> archiveSemester(@PathVariable UUID id) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Semester archived.", adminService.archiveSemester(id, admin.getId(), admin.getEmail())));
    }

    @PostMapping("/semesters/advance")
    public ResponseEntity<ApiResponse<SemesterDto>> advanceSemester(@RequestBody Map<String, Object> body) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Semester advanced.", adminService.advanceSemester(body, admin.getId(), admin.getEmail())));
    }

    // --- Batches & Curriculum ---
    @GetMapping("/batches")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getBatches() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getBatches()));
    }

    @PostMapping("/batches")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createBatch(@RequestBody Map<String, Object> body) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Batch created.", adminService.createBatch(body, admin.getId(), admin.getEmail())));
    }

    @PatchMapping("/batches/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updateBatch(@PathVariable UUID id, @RequestBody Map<String, Object> body) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Batch updated.", adminService.updateBatch(id, body, admin.getId(), admin.getEmail())));
    }

    @DeleteMapping("/batches/{id}")
    public ResponseEntity<ApiResponse<Map<String, String>>> deleteBatch(@PathVariable UUID id) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        adminService.deleteBatch(id, admin.getId(), admin.getEmail());
        return ResponseEntity.ok(ApiResponse.ok("Batch deleted.", Map.of("id", id.toString())));
    }

    @GetMapping("/batch-courses")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getBatchCourses(
            @RequestParam(required = false) UUID semesterId,
            @RequestParam(required = false) String batch
    ) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getBatchCourses(semesterId, batch)));
    }

    @PostMapping("/batch-courses")
    public ResponseEntity<ApiResponse<Map<String, Object>>> addBatchCourse(@RequestBody Map<String, Object> body) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Course assigned to batch.", adminService.addBatchCourse(body, admin.getId(), admin.getEmail())));
    }

    @DeleteMapping("/batch-courses/{id}")
    public ResponseEntity<ApiResponse<Map<String, String>>> removeBatchCourse(@PathVariable UUID id) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        adminService.removeBatchCourse(id, admin.getId(), admin.getEmail());
        return ResponseEntity.ok(ApiResponse.ok("Removed.", Map.of("id", id.toString())));
    }

    @GetMapping("/semester-courses")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getSemesterCourses(@RequestParam(required = false) UUID semesterId) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getSemesterCourses(semesterId)));
    }

    @PostMapping("/semester-courses")
    public ResponseEntity<ApiResponse<Map<String, Object>>> toggleSemesterCourse(@RequestBody Map<String, Object> body) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Semester course updated.", adminService.toggleSemesterCourse(body, admin.getId(), admin.getEmail())));
    }

    @GetMapping("/specialization-offerings")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getSpecializationOfferings(@RequestParam(required = false) UUID semesterId) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getSpecializationOfferings(semesterId)));
    }

    @PostMapping("/specialization-offerings")
    public ResponseEntity<ApiResponse<Map<String, Object>>> upsertSpecializationOffering(@RequestBody Map<String, Object> body) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Specialization offering updated.", adminService.upsertSpecializationOffering(body, admin.getId(), admin.getEmail())));
    }

    // --- Courses & Sections ---
    @GetMapping("/courses")
    public ResponseEntity<ApiResponse<List<CourseDto>>> getCourses() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAllCourses()));
    }

    @PostMapping("/courses")
    public ResponseEntity<ApiResponse<CourseDto>> createCourse(@RequestBody Map<String, Object> body) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Course created.", adminService.createCourse(body, admin.getId(), admin.getEmail())));
    }

    @PatchMapping("/courses/{id}")
    public ResponseEntity<ApiResponse<CourseDto>> updateCourse(@PathVariable UUID id, @RequestBody Map<String, Object> body) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Course updated.", adminService.updateCourse(id, body, admin.getId(), admin.getEmail())));
    }

    @PostMapping("/courses/import")
    public ResponseEntity<ApiResponse<Map<String, Object>>> importCourses(
            @RequestBody List<Map<String, Object>> rows,
            @RequestParam(defaultValue = "false") boolean updateExisting
    ) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Courses imported.", adminService.importCourses(rows, updateExisting, admin.getId(), admin.getEmail())));
    }

    @GetMapping("/sections")
    public ResponseEntity<ApiResponse<List<SectionDto>>> getSections(
            @RequestParam(required = false) UUID semesterId,
            @RequestParam(required = false) UUID courseId
    ) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getSections(semesterId, courseId)));
    }

    @PostMapping("/sections")
    public ResponseEntity<ApiResponse<SectionDto>> createSection(@RequestBody Map<String, Object> body) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Section created.", adminService.createSection(body, admin.getId(), admin.getEmail())));
    }

    @PatchMapping("/sections/{id}")
    public ResponseEntity<ApiResponse<SectionDto>> updateSection(@PathVariable UUID id, @RequestBody Map<String, Object> body) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Section updated.", adminService.updateSection(id, body, admin.getId(), admin.getEmail())));
    }

    @DeleteMapping("/sections/{id}")
    public ResponseEntity<ApiResponse<Map<String, String>>> deleteSection(@PathVariable UUID id) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        adminService.deleteSection(id, admin.getId(), admin.getEmail());
        return ResponseEntity.ok(ApiResponse.ok("Section deleted.", Map.of("id", id.toString())));
    }

    // --- Payments & Registrations ---
    @GetMapping("/payments")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getPayments(@RequestParam(required = false) UUID semesterId) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getPayments(semesterId)));
    }

    @PatchMapping("/payments")
    public ResponseEntity<ApiResponse<Map<String, Object>>> updatePayment(@RequestBody Map<String, Object> body) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Payment clearance updated.", adminService.updatePaymentClearance(body, admin.getId(), admin.getEmail())));
    }

    @GetMapping("/payments/audit")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getPaymentAudit(
            @RequestParam(required = false) UUID studentId,
            @RequestParam(required = false) UUID semesterId
    ) {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getPaymentAudit(studentId, semesterId)));
    }

    @GetMapping("/registrations")
    public ResponseEntity<ApiResponse<List<RegistrationApplicationResponse>>> getRegistrations() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAllRegistrations()));
    }

    @DeleteMapping("/registrations/{id}")
    public ResponseEntity<ApiResponse<Map<String, String>>> deleteRegistration(@PathVariable UUID id) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        adminService.deleteRegistration(id, admin.getId(), admin.getEmail());
        return ResponseEntity.ok(ApiResponse.ok("Registration deleted.", Map.of("id", id.toString())));
    }

    // --- Authorized Personal Emails ---
    @GetMapping("/emails")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getAuthorizedEmails() {
        return ResponseEntity.ok(ApiResponse.ok(adminService.getAuthorizedEmails()));
    }

    @PostMapping("/emails")
    public ResponseEntity<ApiResponse<Map<String, Object>>> authorizeEmail(@RequestBody Map<String, Object> body) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Email authorized.", adminService.authorizeEmail(body, admin.getId(), admin.getEmail())));
    }

    @PatchMapping("/emails/{id}/toggle")
    public ResponseEntity<ApiResponse<Map<String, Object>>> toggleEmail(@PathVariable UUID id) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        return ResponseEntity.ok(ApiResponse.ok("Email status toggled.", adminService.toggleAuthorizedEmail(id, admin.getId(), admin.getEmail())));
    }

    @DeleteMapping("/emails/{id}")
    public ResponseEntity<ApiResponse<Map<String, String>>> revokeEmail(@PathVariable UUID id) {
        AuthenticatedUser admin = SecurityUtils.requireCurrentUser();
        adminService.revokeAuthorizedEmail(id, admin.getId(), admin.getEmail());
        return ResponseEntity.ok(ApiResponse.ok("Email authorization revoked.", Map.of("id", id.toString())));
    }
}
