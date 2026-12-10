package com.courseregdiu;

import com.courseregdiu.advisor.entity.Advisor;
import com.courseregdiu.advisor.entity.AdvisorAssignmentRule;
import com.courseregdiu.advisor.repository.AdvisorRepository;
import com.courseregdiu.advisor.service.StudentIdRangeParser;
import com.courseregdiu.course.entity.Course;
import com.courseregdiu.course.entity.ScheduleSlot;
import com.courseregdiu.course.entity.Section;
import com.courseregdiu.course.entity.Semester;
import com.courseregdiu.course.repository.CourseRepository;
import com.courseregdiu.course.repository.SectionRepository;
import com.courseregdiu.course.repository.SemesterRepository;
import com.courseregdiu.student.entity.Student;
import com.courseregdiu.student.repository.StudentRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RemediationVerificationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private StudentIdRangeParser rangeParser;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private SemesterRepository semesterRepository;

    @Autowired
    private SectionRepository sectionRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private AdvisorRepository advisorRepository;

    private String loginAndGetToken(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", email, "password", password))))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode root = objectMapper.readTree(result.getResponse().getContentAsString());
        return root.path("data").path("accessToken").asText();
    }

    @Test
    void studentIdRangeParser_supportsMultiRangeCompactLongIdsAndOverlapDetection() {
        StudentIdRangeParser.ParsedRange multi = rangeParser.parse("242-15-001 \u2013 242-15-010, 242-15-020 - 242-15-030");
        assertThat(multi.errors()).isEmpty();
        assertThat(multi.segments()).hasSize(2);

        StudentIdRangeParser.ParsedRange compact = rangeParser.parse("262-15-001-262-15-010");
        assertThat(compact.errors()).isEmpty();
        assertThat(compact.segments()).hasSize(1);
        assertThat(compact.segments().get(0).matches("262-15-005")).isTrue();
        assertThat(compact.segments().get(0).matches("262-15-5")).isFalse();

        StudentIdRangeParser.ParsedRange longIds = rangeParser.parse("0242310005101001 to 0242310005101066");
        assertThat(longIds.errors()).isEmpty();
        assertThat(longIds.segments().get(0).matches("0242310005101033")).isTrue();

        StudentIdRangeParser.ParsedRange overlapping = rangeParser.parse("242-15-008 to 242-15-015");
        assertThat(rangeParser.doRulesOverlap(multi, overlapping)).isTrue();

        // Specificity rank: individual (1) < range (2) < allInBatch (3)
        Advisor adv = advisorRepository.findAll().get(0);
        Semester sem = semesterRepository.findFirstByActiveTrue().orElseThrow();
        AdvisorAssignmentRule indRule = new AdvisorAssignmentRule(adv, sem, "60", "222-15-5001", null, null, null, null, "222-15-5001", false);
        AdvisorAssignmentRule rangeRule = new AdvisorAssignmentRule(adv, sem, "60", "222-15-5001 to 222-15-5050", "222-15-", 5001, 5050, compact.segmentsJson(), null, false);
        AdvisorAssignmentRule allRule = new AdvisorAssignmentRule(adv, sem, "60", "All", null, null, null, null, null, true);

        assertThat(indRule.getSpecificityRank()).isLessThan(rangeRule.getSpecificityRank());
        assertThat(rangeRule.getSpecificityRank()).isLessThan(allRule.getSpecificityRank());
    }

    @Test
    void googleTokenRejection_andAuthorizedPersonalEmailRevocation() throws Exception {
        // Invalid Google ID token is rejected (401)
        mockMvc.perform(post("/api/auth/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("idToken", "invalid.fake.token"))))
                .andExpect(status().isUnauthorized());

        // Authorized personal email can log in with linked user's password
        String personalToken = loginAndGetToken("dr.rahman.ahmed@gmail.com", "TestPassword@2026");
        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + personalToken))
                .andExpect(status().isOk());

        // Admin toggles that authorized email off -> JWT is immediately rejected on next request
        String adminToken = loginAndGetToken("admin@diu.edu.bd", "TestPassword@2026");
        MvcResult emailsRes = mockMvc.perform(get("/api/admin/emails")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode emails = objectMapper.readTree(emailsRes.getResponse().getContentAsString()).path("data");
        String targetEmailId = null;
        for (JsonNode node : emails) {
            if ("dr.rahman.ahmed@gmail.com".equalsIgnoreCase(node.path("email").asText())) {
                targetEmailId = node.path("id").asText();
                break;
            }
        }
        assertThat(targetEmailId).isNotNull();

        mockMvc.perform(patch("/api/admin/emails/" + targetEmailId + "/toggle")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.isActive").value(false));

        // Existing JWT for revoked email is now rejected (401)
        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + personalToken))
                .andExpect(status().isUnauthorized());

        // Re-enable for cleanliness
        mockMvc.perform(patch("/api/admin/emails/" + targetEmailId + "/toggle")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.isActive").value(true));
    }

    @Test
    void sectionCapacityIncrement_labTheoryPairing_andScheduleConflict() throws Exception {
        String adminToken = loginAndGetToken("admin@diu.edu.bd", "TestPassword@2026");
        Semester activeSem = semesterRepository.findFirstByActiveTrue().orElseThrow();

        // Create a 1-capacity theory section and a paired lab section
        Course c1 = courseRepository.findByCodeIgnoreCase("CSE215").orElseThrow();
        Course c2 = courseRepository.findByCodeIgnoreCase("CSE411").orElseThrow();

        Section theorySec = sectionRepository.save(new Section(
                c1, activeSem, "60_CAP1", 1, 0, "AB4-101", "Advisor",
                List.of(new ScheduleSlot("Sunday", "10:00", "11:30", "AB4-101"))
        ));
        Section labSec = new Section(
                c2, activeSem, "60_LAB1", 25, 0, "LAB-1", "Advisor",
                List.of(new ScheduleSlot("Sunday", "11:00", "12:30", "LAB-1"))
        );
        labSec.updateSection(null, null, null, null, "LAB", theorySec, null);
        labSec = sectionRepository.save(labSec);

        String student2Token = loginAndGetToken("nusrat222-15-5002@diu.edu.bd", "TestPassword@2026");
        Student student2 = (Student) studentRepository.findAll().stream()
                .filter(s -> "222-15-5002".equals(s.getStudentId()))
                .findFirst().orElseThrow();
        String advisorEmail = studentRepository.findWithAdvisorById(student2.getId())
                .orElseThrow().getAdvisor().getEmail();
        String advisorToken = loginAndGetToken(advisorEmail, "TestPassword@2026");

        // Lab section without parent theory section is rejected (400)
        mockMvc.perform(post("/api/student/applications")
                        .header("Authorization", "Bearer " + student2Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "semesterId", activeSem.getId().toString(),
                                "previousSection", "60_A",
                                "desiredSection", "60_A",
                                "isPaid", true,
                                "courses", List.of(Map.of(
                                        "courseId", c2.getId().toString(),
                                        "courseType", "retake",
                                        "sectionId", labSec.getId().toString()
                                ))
                        ))))
                .andExpect(status().isBadRequest());

        // Overlapping schedule between theorySec (10:00-11:30) and labSec (11:00-12:30) is rejected (400)
        mockMvc.perform(post("/api/student/applications")
                        .header("Authorization", "Bearer " + student2Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "semesterId", activeSem.getId().toString(),
                                "previousSection", "60_A",
                                "desiredSection", "60_A",
                                "isPaid", true,
                                "courses", List.of(
                                        Map.of("courseId", c1.getId().toString(), "courseType", "retake", "sectionId", theorySec.getId().toString()),
                                        Map.of("courseId", c2.getId().toString(), "courseType", "retake", "sectionId", labSec.getId().toString())
                                )
                        ))))
                .andExpect(status().isBadRequest());

        // Valid submission with theorySec (capacity 1, enrolled 0) -> approve -> enrolled becomes 1
        MvcResult submitRes = mockMvc.perform(post("/api/student/applications")
                        .header("Authorization", "Bearer " + student2Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "semesterId", activeSem.getId().toString(),
                                "previousSection", "60_A",
                                "desiredSection", "60_CAP1",
                                "isPaid", true,
                                "courses", List.of(
                                        Map.of("courseId", c1.getId().toString(), "courseType", "retake", "sectionId", theorySec.getId().toString())
                                )
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        String regId = objectMapper.readTree(submitRes.getResponse().getContentAsString()).path("data").path("id").asText();

        mockMvc.perform(patch("/api/advisor/applications/" + regId + "/approve")
                        .header("Authorization", "Bearer " + advisorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("notes", "Approved"))))
                .andExpect(status().isOk());

        Section updatedSec = sectionRepository.findById(theorySec.getId()).orElseThrow();
        assertThat(updatedSec.getEnrolledCount()).isEqualTo(1);
        assertThat(updatedSec.hasCapacityForApproval()).isFalse();

        // Admin deletes approved registration -> enrolledCount decrements back to 0
        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete("/api/admin/registrations/" + regId)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());

        Section afterDeleteSec = sectionRepository.findById(theorySec.getId()).orElseThrow();
        assertThat(afterDeleteSec.getEnrolledCount()).isEqualTo(0);

        // DIU default capacity on section creation: 25 for lab, 50 for theory
        mockMvc.perform(post("/api/admin/sections")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "courseId", c1.getId().toString(),
                                "semesterId", activeSem.getId().toString(),
                                "sectionName", "60_DEF_LAB",
                                "sectionType", "LAB"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.capacity").value(25));
    }
}
