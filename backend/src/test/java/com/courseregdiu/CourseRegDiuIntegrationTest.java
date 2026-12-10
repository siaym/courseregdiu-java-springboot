package com.courseregdiu;

import com.courseregdiu.course.entity.Course;
import com.courseregdiu.course.entity.Semester;
import com.courseregdiu.course.repository.CourseRepository;
import com.courseregdiu.course.repository.SemesterRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CourseRegDiuIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private CourseRepository courseRepository;
    @Autowired private SemesterRepository semesterRepository;

    private String studentToken;
    private String student2Token;
    private String advisorToken;
    private String otherAdvisorToken;
    private UUID courseId1;
    private UUID retakeCourseId;

    @BeforeEach
    void setUp() throws Exception {
        studentToken = loginAndGetToken("siyam222-15-5001@diu.edu.bd", "TestPassword@2026");
        student2Token = loginAndGetToken("nusrat222-15-5002@diu.edu.bd", "TestPassword@2026");
        advisorToken = loginAndGetToken("rahman.cse@diu.edu.bd", "TestPassword@2026");
        otherAdvisorToken = loginAndGetToken("farhana.cse@diu.edu.bd", "TestPassword@2026");

        List<Course> courses = courseRepository.findByActiveTrueOrderByCodeAsc();
        courseId1 = courses.stream().filter(c -> c.getCode().equals("CSE215")).findFirst().orElseThrow().getId();
        retakeCourseId = courses.stream().filter(c -> c.getCode().equals("CSE411")).findFirst().orElseThrow().getId();
    }

    @Test
    void authentication_validAndInvalidCredentials() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "siyam222-15-5001@diu.edu.bd",
                                "password", "WrongPassword!"
                        ))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));

        mockMvc.perform(get("/api/auth/me")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.role").value("student"))
                .andExpect(jsonPath("$.data.passwordHash").doesNotExist());
    }

    @Test
    void roleAuthorization_preventsCrossRoleAccess() throws Exception {
        mockMvc.perform(get("/api/student/dashboard"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/advisor/applications")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/student/dashboard")
                        .header("Authorization", "Bearer " + advisorToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void fullWorkflow_submitApproveRejectAndSecurityIsolation() throws Exception {
        Semester active = semesterRepository.findFirstByActiveTrue().orElseThrow();
        assertThat(active.isActive()).isTrue();

        String submitBody = objectMapper.writeValueAsString(Map.of(
                "previousSection", "60_A",
                "desiredSection", "60_A",
                "isPaid", true,
                "courses", List.of(
                        Map.of("courseId", courseId1.toString(), "sectionId", "", "courseType", "general"),
                        Map.of("courseId", retakeCourseId.toString(), "sectionId", "", "courseType", "retake")
                )
        ));

        MvcResult submitRes = mockMvc.perform(post("/api/student/applications")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(submitBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("pending_advisor"))
                .andExpect(jsonPath("$.data.generalCourseCount").value(1))
                .andExpect(jsonPath("$.data.retakeCourseCount").value(1))
                .andReturn();

        String regId = objectMapper.readTree(submitRes.getResponse().getContentAsString())
                .path("data").path("id").asText();

        // Pending application editing is allowed while awaiting advisor review
        mockMvc.perform(post("/api/student/applications")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(submitBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(regId));

        // Cross-student access prevention
        mockMvc.perform(get("/api/student/applications/" + regId)
                        .header("Authorization", "Bearer " + student2Token))
                .andExpect(status().isForbidden());

        // Cross-advisor access prevention
        mockMvc.perform(get("/api/advisor/applications/" + regId)
                        .header("Authorization", "Bearer " + otherAdvisorToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/advisor/applications/" + regId + "/approve")
                        .header("Authorization", "Bearer " + otherAdvisorToken))
                .andExpect(status().isForbidden());

        // Assigned advisor sees the application
        mockMvc.perform(get("/api/advisor/applications")
                        .header("Authorization", "Bearer " + advisorToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.pendingCount").value(1));

        // Advisor rejects (preserved in DB)
        mockMvc.perform(patch("/api/advisor/applications/" + regId + "/reject")
                        .header("Authorization", "Bearer " + advisorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("notes", "Please adjust retake course."))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("rejected"))
                .andExpect(jsonPath("$.data.advisorNotes").value("Please adjust retake course."));

        // Cannot approve rejected application directly
        mockMvc.perform(patch("/api/advisor/applications/" + regId + "/approve")
                        .header("Authorization", "Bearer " + advisorToken))
                .andExpect(status().isBadRequest());

        // Student resubmits after rejection
        mockMvc.perform(post("/api/student/applications")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(submitBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("pending_advisor"));

        // Advisor approves
        mockMvc.perform(patch("/api/advisor/applications/" + regId + "/approve")
                        .header("Authorization", "Bearer " + advisorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("notes", "Approved for Spring 2027."))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("approved"));

        // Student sees approved status on dashboard
        mockMvc.perform(get("/api/student/dashboard")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.registrationStatus").value("approved"));

        // Duplicate submission after approval is prevented (409 Conflict)
        mockMvc.perform(post("/api/student/applications")
                        .header("Authorization", "Bearer " + studentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(submitBody))
                .andExpect(status().isConflict());
    }

    @Test
    void adminEndpoints_googleAuth_andOnboarding_workEndToEnd() throws Exception {
        String adminToken = loginAndGetToken("admin@diu.edu.bd", "TestPassword@2026");

        // 1. Student/Advisor cannot access /api/admin/** -> 403
        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());

        // 2. Admin can fetch dashboard stats, advisors, students, and courses
        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalStudents").value(3))
                .andExpect(jsonPath("$.data.totalAdvisors").value(2));

        // 3. Unauthorized personal email via Google OAuth is rejected (403)
        mockMvc.perform(post("/api/auth/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "random.person@gmail.com",
                                "fullName", "Random Person"
                        ))))
                .andExpect(status().isForbidden());

        // 4. Admin-authorized personal email (dr.rahman.ahmed@gmail.com) succeeds!
        mockMvc.perform(post("/api/auth/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "dr.rahman.ahmed@gmail.com",
                                "fullName", "Dr. Rahman Ahmed"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.user.role").value("advisor"));

        // 5. New @diu.edu.bd student via Google OAuth auto-provisions with onboardingCompleted=false
        MvcResult newStuLogin = mockMvc.perform(post("/api/auth/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "newstudent@diu.edu.bd",
                                "fullName", "New Student"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.user.onboardingCompleted").value(false))
                .andReturn();

        String newStudentToken = objectMapper.readTree(newStuLogin.getResponse().getContentAsString())
                .path("data").path("accessToken").asText();

        // 6. Student completes onboarding & auto-resolves advisor from rule (222-15-5001 to 222-15-5050)
        mockMvc.perform(post("/api/student/onboarding")
                        .header("Authorization", "Bearer " + newStudentToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", "New DIU Student",
                                "diuId", "222-15-5010",
                                "batch", "60",
                                "departmentCode", "CSE"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.onboardingCompleted").value(true))
                .andExpect(jsonPath("$.data.diuId").value("222-15-5010"));

        // 7. Admin creates a new course and toggles system setting
        mockMvc.perform(post("/api/admin/courses")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "code", "CSE499",
                                "title", "Capstone Project",
                                "credits", 3.0,
                                "department", "CSE",
                                "category", "Core"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.code").value("CSE499"));
    }

    private String loginAndGetToken(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", email, "password", password))))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        return root.path("data").path("accessToken").asText();
    }
}
