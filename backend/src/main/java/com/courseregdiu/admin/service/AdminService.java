package com.courseregdiu.admin.service;

import com.courseregdiu.audit.entity.AuditLog;
import com.courseregdiu.course.dto.CourseDto;
import com.courseregdiu.course.dto.SectionDto;
import com.courseregdiu.course.dto.SemesterDto;
import com.courseregdiu.registration.dto.RegistrationApplicationResponse;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Complete administrative operations contract for CourseRegDIU.
 */
public interface AdminService {
    Map<String, Object> getDashboardStats();
    List<AuditLog> getAuditLogs();
    Map<String, Object> getAuditLogsPaged(String action, String entityType, int page, int size);

    // Admins
    List<Map<String, Object>> getAllAdmins();
    Map<String, Object> createAdmin(Map<String, Object> body, UUID adminId, String adminEmail);
    Map<String, Object> updateAdmin(UUID targetAdminId, Map<String, Object> body, UUID adminId, String adminEmail);

    // Advisors
    List<Map<String, Object>> getAllAdvisors();
    Map<String, Object> createAdvisor(Map<String, Object> body, UUID adminId, String adminEmail);
    Map<String, Object> updateAdvisor(UUID advisorId, Map<String, Object> body, UUID adminId, String adminEmail);

    // Students & Assignments
    List<Map<String, Object>> getAllStudents();
    Map<String, Object> createStudent(Map<String, Object> body, UUID adminId, String adminEmail);
    Map<String, Object> updateStudent(UUID studentId, Map<String, Object> body, UUID adminId, String adminEmail);
    Map<String, Object> reassignStudentAdvisor(UUID studentId, UUID advisorId, UUID adminId, String adminEmail);
    List<Map<String, Object>> getAssignmentRules(UUID semesterId);
    Map<String, Object> createAssignmentRule(Map<String, Object> body, UUID adminId, String adminEmail);
    Map<String, Object> updateAssignmentRule(UUID ruleId, Map<String, Object> body, UUID adminId, String adminEmail);
    void deleteAssignmentRule(UUID ruleId, UUID adminId, String adminEmail);
    Map<String, Object> importRoster(Map<String, Object> body, UUID adminId, String adminEmail);

    // Academic: Departments, Semesters, Batches, Batch-Courses, Semester-Courses, Specializations
    List<Map<String, Object>> getDepartments();
    Map<String, Object> createDepartment(Map<String, Object> body, UUID adminId, String adminEmail);
    Map<String, Object> updateDepartment(UUID deptId, Map<String, Object> body, UUID adminId, String adminEmail);
    void deleteDepartment(UUID deptId, UUID adminId, String adminEmail);

    List<SemesterDto> getSemesters();
    SemesterDto createSemester(Map<String, Object> body, UUID adminId, String adminEmail);
    SemesterDto activateSemester(UUID semesterId, UUID adminId, String adminEmail);
    SemesterDto archiveSemester(UUID semesterId, UUID adminId, String adminEmail);
    SemesterDto advanceSemester(Map<String, Object> body, UUID adminId, String adminEmail);

    List<Map<String, Object>> getBatches();
    Map<String, Object> createBatch(Map<String, Object> body, UUID adminId, String adminEmail);
    Map<String, Object> updateBatch(UUID batchId, Map<String, Object> body, UUID adminId, String adminEmail);
    void deleteBatch(UUID batchId, UUID adminId, String adminEmail);

    List<Map<String, Object>> getBatchCourses(UUID semesterId, String batch);
    Map<String, Object> addBatchCourse(Map<String, Object> body, UUID adminId, String adminEmail);
    void removeBatchCourse(UUID id, UUID adminId, String adminEmail);

    List<Map<String, Object>> getSemesterCourses(UUID semesterId);
    Map<String, Object> toggleSemesterCourse(Map<String, Object> body, UUID adminId, String adminEmail);
    List<Map<String, Object>> getSpecializationOfferings(UUID semesterId);
    Map<String, Object> upsertSpecializationOffering(Map<String, Object> body, UUID adminId, String adminEmail);

    // Courses & Sections
    List<CourseDto> getAllCourses();
    CourseDto createCourse(Map<String, Object> body, UUID adminId, String adminEmail);
    CourseDto updateCourse(UUID courseId, Map<String, Object> body, UUID adminId, String adminEmail);
    Map<String, Object> importCourses(List<Map<String, Object>> rows, boolean updateExisting, UUID adminId, String adminEmail);

    List<SectionDto> getSections(UUID semesterId, UUID courseId);
    SectionDto createSection(Map<String, Object> body, UUID adminId, String adminEmail);
    SectionDto updateSection(UUID sectionId, Map<String, Object> body, UUID adminId, String adminEmail);
    void deleteSection(UUID sectionId, UUID adminId, String adminEmail);

    // Payments & Registrations
    List<Map<String, Object>> getPayments(UUID semesterId);
    Map<String, Object> updatePaymentClearance(Map<String, Object> body, UUID adminId, String adminEmail);
    List<Map<String, Object>> getPaymentAudit(UUID studentId, UUID semesterId);
    List<RegistrationApplicationResponse> getAllRegistrations();
    void deleteRegistration(UUID registrationId, UUID adminId, String adminEmail);

    // Authorized Personal Emails
    List<Map<String, Object>> getAuthorizedEmails();
    Map<String, Object> authorizeEmail(Map<String, Object> body, UUID adminId, String adminEmail);
    Map<String, Object> toggleAuthorizedEmail(UUID id, UUID adminId, String adminEmail);
    void revokeAuthorizedEmail(UUID id, UUID adminId, String adminEmail);
}
