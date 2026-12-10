package com.courseregdiu.admin.service;

import com.courseregdiu.admin.entity.Admin;
import com.courseregdiu.admin.repository.AdminRepository;
import com.courseregdiu.advisor.entity.Advisor;
import com.courseregdiu.advisor.entity.AdvisorAssignmentRule;
import com.courseregdiu.advisor.repository.AdvisorAssignmentRuleRepository;
import com.courseregdiu.advisor.repository.AdvisorRepository;
import com.courseregdiu.advisor.service.StudentIdRangeParser;
import com.courseregdiu.audit.entity.AuditLog;
import com.courseregdiu.audit.service.AuditLogService;
import com.courseregdiu.auth.entity.AuthorizedEmail;
import com.courseregdiu.auth.repository.AuthorizedEmailRepository;
import com.courseregdiu.common.exception.BusinessValidationException;
import com.courseregdiu.common.exception.ResourceNotFoundException;
import com.courseregdiu.course.dto.CourseDto;
import com.courseregdiu.course.dto.SectionDto;
import com.courseregdiu.course.dto.SemesterDto;
import com.courseregdiu.course.entity.Batch;
import com.courseregdiu.course.entity.BatchSemesterCourse;
import com.courseregdiu.course.entity.Course;
import com.courseregdiu.course.entity.Department;
import com.courseregdiu.course.entity.ScheduleSlot;
import com.courseregdiu.course.entity.Section;
import com.courseregdiu.course.entity.Semester;
import com.courseregdiu.course.entity.SemesterCourse;
import com.courseregdiu.course.entity.SpecializationOffering;
import com.courseregdiu.course.repository.BatchRepository;
import com.courseregdiu.course.repository.BatchSemesterCourseRepository;
import com.courseregdiu.course.repository.CourseRepository;
import com.courseregdiu.course.repository.DepartmentRepository;
import com.courseregdiu.course.repository.SectionRepository;
import com.courseregdiu.course.repository.SemesterCourseRepository;
import com.courseregdiu.course.repository.SemesterRepository;
import com.courseregdiu.course.repository.SpecializationOfferingRepository;
import com.courseregdiu.course.service.CourseServiceImpl;
import com.courseregdiu.enums.ApplicationStatus;
import com.courseregdiu.enums.PaymentStatus;
import com.courseregdiu.enums.SemesterSeason;
import com.courseregdiu.registration.dto.RegistrationApplicationResponse;
import com.courseregdiu.registration.entity.PaymentClearance;
import com.courseregdiu.registration.entity.PaymentClearanceAudit;
import com.courseregdiu.registration.entity.Registration;
import com.courseregdiu.registration.entity.RegistrationItem;
import com.courseregdiu.registration.repository.PaymentClearanceAuditRepository;
import com.courseregdiu.registration.repository.PaymentClearanceRepository;
import com.courseregdiu.registration.repository.RegistrationRepository;
import com.courseregdiu.registration.service.RegistrationMapper;
import com.courseregdiu.student.entity.Student;
import com.courseregdiu.student.repository.StudentRepository;
import com.courseregdiu.user.entity.BaseUser;
import com.courseregdiu.user.repository.BaseUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class AdminServiceImpl implements AdminService {

    private static final Set<String> VALID_EMAIL_TYPES = Set.of(
            "primary_diu", "alternative_personal", "advisor_authorized", "admin_authorized"
    );

    private final BaseUserRepository baseUserRepository;
    private final AdminRepository adminRepository;
    private final StudentRepository studentRepository;
    private final AdvisorRepository advisorRepository;
    private final AdvisorAssignmentRuleRepository ruleRepository;
    private final StudentIdRangeParser rangeParser;
    private final DepartmentRepository departmentRepository;
    private final SemesterRepository semesterRepository;
    private final BatchRepository batchRepository;
    private final BatchSemesterCourseRepository batchCourseRepository;
    private final SemesterCourseRepository semesterCourseRepository;
    private final SpecializationOfferingRepository specializationOfferingRepository;
    private final CourseRepository courseRepository;
    private final SectionRepository sectionRepository;
    private final RegistrationRepository registrationRepository;
    private final PaymentClearanceRepository paymentClearanceRepository;
    private final PaymentClearanceAuditRepository paymentClearanceAuditRepository;
    private final AuthorizedEmailRepository authorizedEmailRepository;
    private final AuditLogService auditLogService;
    private final RegistrationMapper registrationMapper;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.demo.default-password:DiuDemo@2026}")
    private String defaultPassword;

    public AdminServiceImpl(
            BaseUserRepository baseUserRepository,
            AdminRepository adminRepository,
            StudentRepository studentRepository,
            AdvisorRepository advisorRepository,
            AdvisorAssignmentRuleRepository ruleRepository,
            StudentIdRangeParser rangeParser,
            DepartmentRepository departmentRepository,
            SemesterRepository semesterRepository,
            BatchRepository batchRepository,
            BatchSemesterCourseRepository batchCourseRepository,
            SemesterCourseRepository semesterCourseRepository,
            SpecializationOfferingRepository specializationOfferingRepository,
            CourseRepository courseRepository,
            SectionRepository sectionRepository,
            RegistrationRepository registrationRepository,
            PaymentClearanceRepository paymentClearanceRepository,
            PaymentClearanceAuditRepository paymentClearanceAuditRepository,
            AuthorizedEmailRepository authorizedEmailRepository,
            AuditLogService auditLogService,
            RegistrationMapper registrationMapper,
            PasswordEncoder passwordEncoder
    ) {
        this.baseUserRepository = baseUserRepository;
        this.adminRepository = adminRepository;
        this.studentRepository = studentRepository;
        this.advisorRepository = advisorRepository;
        this.ruleRepository = ruleRepository;
        this.rangeParser = rangeParser;
        this.departmentRepository = departmentRepository;
        this.semesterRepository = semesterRepository;
        this.batchRepository = batchRepository;
        this.batchCourseRepository = batchCourseRepository;
        this.semesterCourseRepository = semesterCourseRepository;
        this.specializationOfferingRepository = specializationOfferingRepository;
        this.courseRepository = courseRepository;
        this.sectionRepository = sectionRepository;
        this.registrationRepository = registrationRepository;
        this.paymentClearanceRepository = paymentClearanceRepository;
        this.paymentClearanceAuditRepository = paymentClearanceAuditRepository;
        this.authorizedEmailRepository = authorizedEmailRepository;
        this.auditLogService = auditLogService;
        this.registrationMapper = registrationMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getDashboardStats() {
        Semester activeSem = semesterRepository.findFirstByActiveTrue().orElse(null);
        List<Registration> allRegs = registrationRepository.findAllByOrderByCreatedAtDesc();
        long pending = allRegs.stream().filter(r -> r.getStatus() == ApplicationStatus.PENDING_ADVISOR).count();
        long approved = allRegs.stream().filter(r -> r.getStatus() == ApplicationStatus.APPROVED).count();
        long rejected = allRegs.stream().filter(r -> r.getStatus() == ApplicationStatus.REJECTED).count();

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalStudents", studentRepository.count());
        stats.put("totalAdvisors", advisorRepository.count());
        stats.put("totalCourses", courseRepository.count());
        stats.put("totalRegistrations", allRegs.size());
        stats.put("pendingRegistrations", pending);
        stats.put("approvedRegistrations", approved);
        stats.put("rejectedRegistrations", rejected);
        stats.put("activeSemester", activeSem != null ? CourseServiceImpl.toSemesterDto(activeSem) : null);
        stats.put("recentAuditLogs", auditLogService.getRecentLogs().stream().limit(10).toList());
        return stats;
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditLog> getAuditLogs() {
        return auditLogService.getRecentLogs();
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getAuditLogsPaged(String action, String entityType, int page, int size) {
        Page<AuditLog> paged = auditLogService.getPagedLogs(action, entityType, page, size);
        return Map.of(
                "items", paged.getContent(),
                "page", paged.getNumber(),
                "size", paged.getSize(),
                "totalElements", paged.getTotalElements(),
                "totalPages", paged.getTotalPages()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAllAdmins() {
        return adminRepository.findAll().stream().map(a -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", a.getId());
            m.put("fullName", a.getFullName());
            m.put("email", a.getEmail());
            m.put("adminCode", a.getAdminCode());
            m.put("department", a.getDepartment());
            m.put("title", a.getTitle());
            m.put("active", a.isActive());
            return m;
        }).toList();
    }

    @Override
    @Transactional
    public Map<String, Object> createAdmin(Map<String, Object> body, UUID adminId, String adminEmail) {
        String fullName = str(body.get("fullName"));
        String email = str(body.get("email")).toLowerCase();
        String adminCode = strOrDefault(body.get("adminCode"), "ADM-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        String department = strOrDefault(body.get("department"), "CSE");
        String title = strOrDefault(body.get("title"), "Registrar Administrator");
        String rawPassword = strOrDefault(body.get("password"), defaultPassword);

        if (fullName.isEmpty() || email.isEmpty()) {
            throw new BusinessValidationException("Full name and email are required.");
        }
        if (baseUserRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new BusinessValidationException("An account with email " + email + " already exists.");
        }
        if (adminRepository.findByAdminCodeIgnoreCase(adminCode).isPresent()) {
            throw new BusinessValidationException("Admin code " + adminCode + " already exists.");
        }
        Admin saved = adminRepository.save(new Admin(fullName, email, passwordEncoder.encode(rawPassword), department, adminCode, title));
        auditLogService.logWithSnapshot(adminId, adminEmail, "CREATE_ADMIN", "admin", saved.getId().toString(), null, email, null, Map.of("email", email, "adminCode", adminCode));
        return Map.of("id", saved.getId(), "fullName", saved.getFullName(), "email", saved.getEmail(), "adminCode", saved.getAdminCode(), "active", saved.isActive());
    }

    @Override
    @Transactional
    public Map<String, Object> updateAdmin(UUID targetAdminId, Map<String, Object> body, UUID adminId, String adminEmail) {
        Admin target = adminRepository.findById(targetAdminId)
                .orElseThrow(() -> new ResourceNotFoundException("Admin account not found."));
        Boolean active = body.containsKey("active") ? Boolean.parseBoolean(String.valueOf(body.get("active"))) : null;
        if (targetAdminId.equals(adminId) && Boolean.FALSE.equals(active)) {
            throw new BusinessValidationException("You cannot deactivate your own administrator account.");
        }
        target.updateAdmin(
                body.containsKey("fullName") ? str(body.get("fullName")) : null,
                body.containsKey("department") ? str(body.get("department")) : null,
                body.containsKey("title") ? str(body.get("title")) : null,
                active
        );
        Admin saved = adminRepository.save(target);
        auditLogService.log(adminId, adminEmail, "UPDATE_ADMIN", "admin", targetAdminId.toString(), null, saved.getEmail());
        return Map.of("id", saved.getId(), "fullName", saved.getFullName(), "email", saved.getEmail(), "active", saved.isActive());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAllAdvisors() {
        return advisorRepository.findAll().stream().map(AdminServiceImpl::toAdvisorMap).toList();
    }

    @Override
    @Transactional
    public Map<String, Object> createAdvisor(Map<String, Object> body, UUID adminId, String adminEmail) {
        String fullName = str(body.get("fullName"));
        String email = str(body.get("email")).toLowerCase();
        String facultyId = str(body.get("facultyId"));
        String department = strOrDefault(body.get("department"), "CSE");
        String designation = strOrDefault(body.get("designation"), "Academic Advisor");
        String roomNumber = strOrDefault(body.get("roomNumber"), "");
        String consultationHours = strOrDefault(body.get("schedule"), "");
        String rawPassword = strOrDefault(body.get("password"), defaultPassword);

        if (fullName.isEmpty() || email.isEmpty() || facultyId.isEmpty()) {
            throw new BusinessValidationException("Full name, email, and faculty ID are required.");
        }
        if (baseUserRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new BusinessValidationException("An account with email " + email + " already exists.");
        }
        if (advisorRepository.findByFacultyIdIgnoreCase(facultyId).isPresent()) {
            throw new BusinessValidationException("An advisor with faculty ID " + facultyId + " already exists.");
        }

        Advisor advisor = new Advisor(fullName, email, passwordEncoder.encode(rawPassword), department,
                facultyId, designation, roomNumber, consultationHours);
        if (body.get("phone") != null) {
            advisor.updatePhone(str(body.get("phone")));
        }
        Advisor saved = advisorRepository.save(advisor);
        auditLogService.log(adminId, adminEmail, "CREATE_ADVISOR", "advisor", saved.getId().toString(), null, email);
        return toAdvisorMap(saved);
    }

    @Override
    @Transactional
    public Map<String, Object> updateAdvisor(UUID advisorId, Map<String, Object> body, UUID adminId, String adminEmail) {
        Advisor advisor = advisorRepository.findById(advisorId)
                .orElseThrow(() -> new ResourceNotFoundException("Advisor not found."));
        advisor.updateAdvisorAdmin(
                body.containsKey("fullName") ? str(body.get("fullName")) : null,
                body.containsKey("department") ? str(body.get("department")) : null,
                body.containsKey("designation") ? str(body.get("designation")) : null,
                body.containsKey("roomNumber") ? str(body.get("roomNumber")) : null,
                body.containsKey("schedule") ? str(body.get("schedule")) : null,
                body.containsKey("phone") ? str(body.get("phone")) : null,
                body.containsKey("active") ? Boolean.parseBoolean(String.valueOf(body.get("active"))) : null
        );
        Advisor saved = advisorRepository.save(advisor);
        auditLogService.log(adminId, adminEmail, "UPDATE_ADVISOR", "advisor", advisorId.toString(), null, null);
        return toAdvisorMap(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAllStudents() {
        return studentRepository.findAllByOrderByStudentIdAsc().stream().map(s -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", s.getId());
            m.put("fullName", s.getFullName());
            m.put("email", s.getEmail());
            m.put("studentId", s.getStudentId());
            m.put("batch", s.getBatch());
            m.put("department", s.getDepartment());
            m.put("cgpa", s.getCgpa());
            m.put("completedCredits", s.getCompletedCredits());
            m.put("phone", s.getPhone());
            m.put("onboardingCompleted", s.isOnboardingCompleted());
            m.put("active", s.isActive());
            m.put("advisorId", s.getAdvisor() != null ? s.getAdvisor().getId() : null);
            m.put("advisorName", s.getAdvisor() != null ? s.getAdvisor().getFullName() : null);
            return m;
        }).toList();
    }

    @Override
    @Transactional
    public Map<String, Object> createStudent(Map<String, Object> body, UUID adminId, String adminEmail) {
        String fullName = str(body.get("fullName"));
        String email = str(body.get("email")).toLowerCase();
        String studentId = str(body.get("studentId"));
        String batch = str(body.get("batch")).replaceAll("\\D+", "");
        String department = strOrDefault(body.get("department"), "CSE");
        String rawPassword = strOrDefault(body.get("password"), defaultPassword);

        if (fullName.isEmpty() || email.isEmpty() || studentId.isEmpty() || batch.isEmpty()) {
            throw new BusinessValidationException("Full name, email, student ID, and batch are required.");
        }
        if (baseUserRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new BusinessValidationException("An account with email " + email + " already exists.");
        }
        if (studentRepository.findByStudentId(studentId).isPresent()) {
            throw new BusinessValidationException("Student ID " + studentId + " already exists.");
        }
        Student saved = studentRepository.save(new Student(fullName, email, passwordEncoder.encode(rawPassword), department,
                studentId, batch, BigDecimal.ZERO, 0, null));
        auditLogService.log(adminId, adminEmail, "CREATE_STUDENT", "student", saved.getId().toString(), null, studentId);
        return Map.of("id", saved.getId(), "fullName", saved.getFullName(), "email", saved.getEmail(), "studentId", saved.getStudentId(), "batch", saved.getBatch(), "active", saved.isActive());
    }

    @Override
    @Transactional
    public Map<String, Object> updateStudent(UUID studentId, Map<String, Object> body, UUID adminId, String adminEmail) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found."));
        String newDiuId = body.containsKey("studentId") ? str(body.get("studentId")) : null;
        if (newDiuId != null && !newDiuId.isEmpty() && !newDiuId.equalsIgnoreCase(student.getStudentId())) {
            studentRepository.findByStudentId(newDiuId).ifPresent(existing -> {
                if (!existing.getId().equals(studentId)) {
                    throw new BusinessValidationException("Student ID " + newDiuId + " is already assigned to another student.");
                }
            });
        }
        student.updateStudentAdmin(
                body.containsKey("fullName") ? str(body.get("fullName")) : null,
                newDiuId,
                body.containsKey("batch") ? str(body.get("batch")).replaceAll("\\D+", "") : null,
                body.containsKey("department") ? str(body.get("department")) : null,
                body.containsKey("phone") ? str(body.get("phone")) : null,
                body.containsKey("active") ? Boolean.parseBoolean(String.valueOf(body.get("active"))) : null
        );
        Student saved = studentRepository.save(student);
        auditLogService.log(adminId, adminEmail, "UPDATE_STUDENT", "student", studentId.toString(), null, saved.getStudentId());
        return Map.of("id", saved.getId(), "fullName", saved.getFullName(), "studentId", saved.getStudentId(), "active", saved.isActive());
    }

    @Override
    @Transactional
    public Map<String, Object> reassignStudentAdvisor(UUID studentId, UUID advisorId, UUID adminId, String adminEmail) {
        Student student = studentRepository.findWithAdvisorById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found."));
        Advisor advisor = advisorRepository.findById(advisorId)
                .orElseThrow(() -> new ResourceNotFoundException("Advisor not found."));
        student.assignAdvisor(advisor);
        studentRepository.save(student);
        auditLogService.log(adminId, adminEmail, "REASSIGN_ADVISOR", "student", studentId.toString(),
                "Assigned to " + advisor.getFullName(), null);
        return Map.of("studentId", studentId, "advisorId", advisorId, "advisorName", advisor.getFullName());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAssignmentRules(UUID semesterId) {
        List<AdvisorAssignmentRule> rules = semesterId != null
                ? ruleRepository.findBySemesterIdAndActiveTrueOrderByCreatedAtDesc(semesterId)
                : ruleRepository.findAllByOrderByCreatedAtDesc();
        return rules.stream().map(AdminServiceImpl::toRuleMap).toList();
    }

    @Override
    @Transactional
    public Map<String, Object> createAssignmentRule(Map<String, Object> body, UUID adminId, String adminEmail) {
        UUID advisorId = UUID.fromString(str(body.get("advisorId")));
        UUID semesterId = body.get("semesterId") != null && !str(body.get("semesterId")).isEmpty()
                ? UUID.fromString(str(body.get("semesterId")))
                : semesterRepository.findFirstByActiveTrue()
                        .orElseThrow(() -> new ResourceNotFoundException("No active semester found.")).getId();
        String batchCode = str(body.get("batch")).replaceAll("\\D+", "");
        String rawExpression = str(body.get("rawExpression"));

        Advisor advisor = advisorRepository.findById(advisorId)
                .orElseThrow(() -> new ResourceNotFoundException("Advisor not found."));
        Semester semester = semesterRepository.findById(semesterId)
                .orElseThrow(() -> new ResourceNotFoundException("Semester not found."));

        StudentIdRangeParser.ParsedRange parsed = rangeParser.parse(rawExpression);
        if (!parsed.errors().isEmpty()) {
            throw new BusinessValidationException(String.join("; ", parsed.errors()));
        }

        boolean confirmOverwrite = Boolean.parseBoolean(String.valueOf(body.getOrDefault("confirmOverwriteConflicts", false)));
        List<AdvisorAssignmentRule> existingRules = ruleRepository.findBySemesterIdAndActiveTrueOrderByCreatedAtDesc(semesterId);
        for (AdvisorAssignmentRule existing : existingRules) {
            if (!existing.getBatchCode().equalsIgnoreCase(batchCode)) continue;
            StudentIdRangeParser.ParsedRange existingParsed = rangeParser.parse(existing.getRawExpression());
            if (rangeParser.doRulesOverlap(parsed, existingParsed) && !confirmOverwrite) {
                throw new BusinessValidationException(
                        "Assignment rule overlaps with existing rule for advisor " + existing.getAdvisor().getFullName()
                                + " (" + existing.getRawExpression() + "). Pass confirmOverwriteConflicts=true to override."
                );
            }
        }

        AdvisorAssignmentRule rule = ruleRepository.save(new AdvisorAssignmentRule(
                advisor, semester, batchCode, rawExpression,
                parsed.prefix(), parsed.startSuffix(), parsed.endSuffix(),
                parsed.segmentsJson(), parsed.individualIds(), parsed.allInBatch()
        ));

        int matchedStudents = applyRuleToMatchingStudents(rule, confirmOverwrite);
        auditLogService.logWithSnapshot(adminId, adminEmail, "CREATE_ASSIGNMENT_RULE", "advisor_assignment_rule",
                rule.getId().toString(), "Matched " + matchedStudents + " students", rawExpression, null, toRuleMap(rule));

        Map<String, Object> res = new LinkedHashMap<>(toRuleMap(rule));
        res.put("matchedStudentsCount", matchedStudents);
        return res;
    }

    @Override
    @Transactional
    public Map<String, Object> updateAssignmentRule(UUID ruleId, Map<String, Object> body, UUID adminId, String adminEmail) {
        AdvisorAssignmentRule rule = ruleRepository.findById(ruleId)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment rule not found."));
        Map<String, Object> before = toRuleMap(rule);

        if (body.containsKey("active")) {
            rule.setActive(Boolean.parseBoolean(String.valueOf(body.get("active"))));
        }
        if (body.containsKey("rawExpression") || body.containsKey("batch")) {
            String batchCode = body.containsKey("batch")
                    ? str(body.get("batch")).replaceAll("\\D+", "")
                    : rule.getBatchCode();
            String rawExpr = body.containsKey("rawExpression")
                    ? str(body.get("rawExpression"))
                    : rule.getRawExpression();
            StudentIdRangeParser.ParsedRange parsed = rangeParser.parse(rawExpr);
            if (!parsed.errors().isEmpty()) {
                throw new BusinessValidationException(String.join("; ", parsed.errors()));
            }
            rule.updateRule(
                    batchCode, rawExpr,
                    parsed.prefix(), parsed.startSuffix(), parsed.endSuffix(),
                    parsed.segmentsJson(), parsed.individualIds(), parsed.allInBatch()
            );
        }
        AdvisorAssignmentRule saved = ruleRepository.save(rule);
        auditLogService.logWithSnapshot(adminId, adminEmail, "UPDATE_ASSIGNMENT_RULE", "advisor_assignment_rule",
                ruleId.toString(), null, saved.getRawExpression(), before, toRuleMap(saved));
        return toRuleMap(saved);
    }

    @Override
    @Transactional
    public void deleteAssignmentRule(UUID ruleId, UUID adminId, String adminEmail) {
        ruleRepository.deleteById(ruleId);
        auditLogService.log(adminId, adminEmail, "DELETE_ASSIGNMENT_RULE", "advisor_assignment_rule", ruleId.toString(), null, null);
    }

    @Override
    @Transactional
    @SuppressWarnings("unchecked")
    public Map<String, Object> importRoster(Map<String, Object> body, UUID adminId, String adminEmail) {
        UUID semesterId = body.get("semesterId") != null && !str(body.get("semesterId")).isEmpty()
                ? UUID.fromString(str(body.get("semesterId")))
                : semesterRepository.findFirstByActiveTrue()
                        .orElseThrow(() -> new ResourceNotFoundException("No active semester found.")).getId();
        Semester semester = semesterRepository.findById(semesterId)
                .orElseThrow(() -> new ResourceNotFoundException("Semester not found."));

        List<Map<String, Object>> rows = (List<Map<String, Object>>) body.getOrDefault("rows", List.of());
        boolean overwriteManual = Boolean.parseBoolean(String.valueOf(body.getOrDefault("overwriteManual", false)));
        int rulesCreated = 0;
        int studentsMatched = 0;
        List<Map<String, Object>> rowErrors = new ArrayList<>();

        for (int i = 0; i < rows.size(); i++) {
            Map<String, Object> row = rows.get(i);
            String email = str(row.get("advisorEmail")).toLowerCase();
            String fullName = strOrDefault(row.get("advisorName"), email.contains("@") ? email.split("@")[0] : "");
            String batch = str(row.get("batch")).replaceAll("\\D+", "");
            String rangeExpr = str(row.get("studentIdRange"));
            if (email.isEmpty() || batch.isEmpty() || rangeExpr.isEmpty()) {
                rowErrors.add(Map.of("rowIndex", i + 1, "error", "Missing advisorEmail, batch, or studentIdRange."));
                continue;
            }

            StudentIdRangeParser.ParsedRange parsed = rangeParser.parse(rangeExpr);
            if (!parsed.errors().isEmpty()) {
                rowErrors.add(Map.of("rowIndex", i + 1, "email", email, "error", String.join("; ", parsed.errors())));
                continue;
            }

            Advisor advisor = baseUserRepository.findByEmailIgnoreCase(email)
                    .filter(u -> u instanceof Advisor)
                    .map(u -> (Advisor) u)
                    .orElseGet(() -> advisorRepository.save(new Advisor(
                            fullName, email, passwordEncoder.encode(defaultPassword),
                            strOrDefault(row.get("department"), "CSE"),
                            "FAC-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase(),
                            "Academic Advisor", "", ""
                    )));

            AdvisorAssignmentRule rule = ruleRepository.save(new AdvisorAssignmentRule(
                    advisor, semester, batch, rangeExpr,
                    parsed.prefix(), parsed.startSuffix(), parsed.endSuffix(),
                    parsed.segmentsJson(), parsed.individualIds(), parsed.allInBatch()
            ));
            rulesCreated++;
            studentsMatched += applyRuleToMatchingStudents(rule, overwriteManual);
        }

        auditLogService.log(adminId, adminEmail, "IMPORT_ROSTER", "roster", semesterId.toString(),
                "Imported " + rulesCreated + " rules, matched " + studentsMatched + " students", null);
        return Map.of(
                "rulesCreated", rulesCreated,
                "studentsMatched", studentsMatched,
                "errorCount", rowErrors.size(),
                "rowErrors", rowErrors
        );
    }

    private int applyRuleToMatchingStudents(AdvisorAssignmentRule rule, boolean overwriteExisting) {
        int count = 0;
        for (Student student : studentRepository.findAll()) {
            if ((overwriteExisting || student.getAdvisor() == null)
                    && rule.matchesStudentId(student.getStudentId(), student.getBatch())) {
                student.assignAdvisor(rule.getAdvisor());
                studentRepository.save(student);
                count++;
            }
        }
        return count;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getDepartments() {
        return departmentRepository.findAllByOrderByCodeAsc().stream().map(d -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", d.getId());
            m.put("code", d.getCode());
            m.put("name", d.getName());
            m.put("faculty", d.getFaculty());
            return m;
        }).toList();
    }

    @Override
    @Transactional
    public Map<String, Object> createDepartment(Map<String, Object> body, UUID adminId, String adminEmail) {
        String code = str(body.get("code")).toUpperCase();
        String name = str(body.get("name"));
        String faculty = str(body.get("faculty"));
        if (code.isEmpty() || name.isEmpty()) {
            throw new BusinessValidationException("Department code and name are required.");
        }
        if (departmentRepository.findByCodeIgnoreCase(code).isPresent()) {
            throw new BusinessValidationException("Department " + code + " already exists.");
        }
        Department saved = departmentRepository.save(new Department(code, name, faculty));
        auditLogService.log(adminId, adminEmail, "CREATE_DEPARTMENT", "department", saved.getId().toString(), null, code);
        return Map.of("id", saved.getId(), "code", saved.getCode(), "name", saved.getName(), "faculty", saved.getFaculty());
    }

    @Override
    @Transactional
    public Map<String, Object> updateDepartment(UUID deptId, Map<String, Object> body, UUID adminId, String adminEmail) {
        Department dept = departmentRepository.findById(deptId)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found."));
        dept.update(str(body.get("name")), str(body.get("faculty")));
        Department saved = departmentRepository.save(dept);
        auditLogService.log(adminId, adminEmail, "UPDATE_DEPARTMENT", "department", deptId.toString(), null, saved.getCode());
        return Map.of("id", saved.getId(), "code", saved.getCode(), "name", saved.getName(), "faculty", saved.getFaculty());
    }

    @Override
    @Transactional
    public void deleteDepartment(UUID deptId, UUID adminId, String adminEmail) {
        departmentRepository.deleteById(deptId);
        auditLogService.log(adminId, adminEmail, "DELETE_DEPARTMENT", "department", deptId.toString(), null, null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SemesterDto> getSemesters() {
        return semesterRepository.findAllByOrderByActiveDescTermYearDesc().stream()
                .map(CourseServiceImpl::toSemesterDto).toList();
    }

    @Override
    @Transactional
    public SemesterDto createSemester(Map<String, Object> body, UUID adminId, String adminEmail) {
        String code = str(body.get("code"));
        String name = str(body.get("name"));
        int year = Integer.parseInt(String.valueOf(body.get("year")));
        SemesterSeason season = SemesterSeason.fromDbValue(str(body.get("season")));
        boolean active = Boolean.parseBoolean(String.valueOf(body.getOrDefault("isActive", false)));

        if (semesterRepository.findByCodeIgnoreCase(code).isPresent()) {
            throw new BusinessValidationException("Semester code " + code + " already exists.");
        }
        if (semesterRepository.findByTermYearAndSeason(year, season).isPresent()) {
            throw new BusinessValidationException("Semester " + season.getDbValue() + " " + year + " already exists.");
        }

        if (active) {
            semesterRepository.findAll().forEach(s -> {
                if (s.isActive()) {
                    s.setActive(false);
                    semesterRepository.save(s);
                }
            });
        }

        Semester sem = new Semester(code, name, year, season, active);
        if (body.get("registrationStartsAt") != null && !str(body.get("registrationStartsAt")).isEmpty()) {
            sem.setRegistrationStartsAt(OffsetDateTime.parse(str(body.get("registrationStartsAt"))));
        }
        if (body.get("registrationEndsAt") != null && !str(body.get("registrationEndsAt")).isEmpty()) {
            sem.setRegistrationEndsAt(OffsetDateTime.parse(str(body.get("registrationEndsAt"))));
        }
        Semester saved = semesterRepository.save(sem);
        auditLogService.log(adminId, adminEmail, "CREATE_SEMESTER", "semester", saved.getId().toString(), null, saved.getDisplayLabel());
        return CourseServiceImpl.toSemesterDto(saved);
    }

    @Override
    @Transactional
    public SemesterDto activateSemester(UUID semesterId, UUID adminId, String adminEmail) {
        Semester target = semesterRepository.findById(semesterId)
                .orElseThrow(() -> new ResourceNotFoundException("Semester not found."));
        for (Semester s : semesterRepository.findAll()) {
            boolean isTarget = s.getId().equals(semesterId);
            s.setActive(isTarget);
            if (isTarget) {
                s.setArchived(false);
            }
            semesterRepository.save(s);
        }
        auditLogService.log(adminId, adminEmail, "ACTIVATE_SEMESTER", "semester", semesterId.toString(), null, target.getDisplayLabel());
        return CourseServiceImpl.toSemesterDto(target);
    }

    @Override
    @Transactional
    public SemesterDto archiveSemester(UUID semesterId, UUID adminId, String adminEmail) {
        Semester target = semesterRepository.findById(semesterId)
                .orElseThrow(() -> new ResourceNotFoundException("Semester not found."));
        if (target.isActive()) {
            throw new BusinessValidationException("Cannot archive the currently active semester. Activate another semester first.");
        }
        target.setArchived(true);
        Semester saved = semesterRepository.save(target);
        auditLogService.log(adminId, adminEmail, "ARCHIVE_SEMESTER", "semester", semesterId.toString(), null, saved.getDisplayLabel());
        return CourseServiceImpl.toSemesterDto(saved);
    }

    @Override
    @Transactional
    public SemesterDto advanceSemester(Map<String, Object> body, UUID adminId, String adminEmail) {
        Semester current = semesterRepository.findFirstByActiveTrue().orElse(null);
        int nextYear;
        SemesterSeason nextSeason;
        if (body.containsKey("year") && body.containsKey("season")) {
            nextYear = Integer.parseInt(String.valueOf(body.get("year")));
            nextSeason = SemesterSeason.fromDbValue(str(body.get("season")));
        } else if (current != null) {
            if (current.getSeason() == SemesterSeason.SPRING) {
                nextSeason = SemesterSeason.SUMMER;
                nextYear = current.getTermYear();
            } else if (current.getSeason() == SemesterSeason.SUMMER) {
                nextSeason = SemesterSeason.FALL;
                nextYear = current.getTermYear();
            } else {
                nextSeason = SemesterSeason.SPRING;
                nextYear = current.getTermYear() + 1;
            }
        } else {
            nextYear = OffsetDateTime.now().getYear();
            nextSeason = SemesterSeason.SPRING;
        }

        if (current != null) {
            current.setActive(false);
            current.setArchived(true);
            semesterRepository.save(current);
        }

        Semester target = semesterRepository.findByTermYearAndSeason(nextYear, nextSeason)
                .orElseGet(() -> {
                    String label = nextSeason.name().charAt(0) + nextSeason.name().substring(1).toLowerCase() + " " + nextYear;
                    String code = nextSeason.name().substring(0, 2) + nextYear;
                    return new Semester(code, label, nextYear, nextSeason, true);
                });
        target.setActive(true);
        target.setArchived(false);
        Semester saved = semesterRepository.save(target);
        auditLogService.log(adminId, adminEmail, "ADVANCE_SEMESTER", "semester", saved.getId().toString(), null, saved.getDisplayLabel());
        return CourseServiceImpl.toSemesterDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getBatches() {
        return batchRepository.findAllByOrderByCodeAsc().stream().map(b -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", b.getId());
            m.put("name", b.getName());
            m.put("code", b.getCode());
            m.put("departmentCode", b.getDepartmentCode());
            m.put("isActive", b.isActive());
            return m;
        }).toList();
    }

    @Override
    @Transactional
    public Map<String, Object> createBatch(Map<String, Object> body, UUID adminId, String adminEmail) {
        String code = str(body.get("code")).replaceAll("\\D+", "");
        String name = strOrDefault(body.get("name"), "Batch " + code);
        String dept = strOrDefault(body.get("departmentCode"), "CSE");
        if (batchRepository.findByCodeIgnoreCase(code).isPresent()) {
            throw new BusinessValidationException("Batch " + code + " already exists.");
        }
        Batch saved = batchRepository.save(new Batch(name, code, dept));
        auditLogService.log(adminId, adminEmail, "CREATE_BATCH", "batch", saved.getId().toString(), null, code);
        return Map.of("id", saved.getId(), "name", saved.getName(), "code", saved.getCode(), "departmentCode", saved.getDepartmentCode(), "isActive", saved.isActive());
    }

    @Override
    @Transactional
    public Map<String, Object> updateBatch(UUID batchId, Map<String, Object> body, UUID adminId, String adminEmail) {
        Batch batch = batchRepository.findById(batchId)
                .orElseThrow(() -> new ResourceNotFoundException("Batch not found."));
        if (body.containsKey("name") && !str(body.get("name")).isEmpty()) {
            batch.setName(str(body.get("name")));
        }
        if (body.containsKey("active") || body.containsKey("isActive")) {
            Object rawActive = body.containsKey("active") ? body.get("active") : body.get("isActive");
            batch.setActive(Boolean.parseBoolean(String.valueOf(rawActive)));
        }
        Batch saved = batchRepository.save(batch);
        auditLogService.log(adminId, adminEmail, "UPDATE_BATCH", "batch", batchId.toString(), null, saved.getCode());
        return Map.of("id", saved.getId(), "name", saved.getName(), "code", saved.getCode(), "departmentCode", saved.getDepartmentCode(), "isActive", saved.isActive());
    }

    @Override
    @Transactional
    public void deleteBatch(UUID batchId, UUID adminId, String adminEmail) {
        batchRepository.deleteById(batchId);
        auditLogService.log(adminId, adminEmail, "DELETE_BATCH", "batch", batchId.toString(), null, null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getBatchCourses(UUID semesterId, String batch) {
        UUID targetSem = semesterId != null ? semesterId : semesterRepository.findFirstByActiveTrue()
                .orElseThrow(() -> new ResourceNotFoundException("No active semester found.")).getId();
        List<BatchSemesterCourse> list = (batch != null && !batch.isBlank())
                ? batchCourseRepository.findBySemesterIdAndBatchCodeAndActiveTrue(targetSem, batch.replaceAll("\\D+", ""))
                : batchCourseRepository.findBySemesterIdAndActiveTrueOrderByBatchCodeAsc(targetSem);
        return list.stream().map(b -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", b.getId());
            m.put("semesterId", b.getSemester().getId());
            m.put("batch", b.getBatchCode());
            m.put("courseId", b.getCourse().getId());
            m.put("courseCode", b.getCourse().getCode());
            m.put("courseTitle", b.getCourse().getTitle());
            m.put("credits", b.getCourse().getCredits());
            return m;
        }).toList();
    }

    @Override
    @Transactional
    public Map<String, Object> addBatchCourse(Map<String, Object> body, UUID adminId, String adminEmail) {
        UUID semesterId = body.get("semesterId") != null && !str(body.get("semesterId")).isEmpty()
                ? UUID.fromString(str(body.get("semesterId")))
                : semesterRepository.findFirstByActiveTrue()
                        .orElseThrow(() -> new ResourceNotFoundException("No active semester found.")).getId();
        String batch = str(body.get("batch")).replaceAll("\\D+", "");
        UUID courseId = UUID.fromString(str(body.get("courseId")));

        Semester sem = semesterRepository.findById(semesterId).orElseThrow(() -> new ResourceNotFoundException("Semester not found."));
        Course course = courseRepository.findById(courseId).orElseThrow(() -> new ResourceNotFoundException("Course not found."));

        BatchSemesterCourse existing = batchCourseRepository
                .findBySemesterIdAndBatchCodeAndCourseId(semesterId, batch, courseId).orElse(null);
        if (existing != null) {
            existing.setActive(true);
            batchCourseRepository.save(existing);
            return Map.of("id", existing.getId(), "batch", batch, "courseCode", course.getCode());
        }
        BatchSemesterCourse saved = batchCourseRepository.save(new BatchSemesterCourse(sem, batch, course));
        auditLogService.log(adminId, adminEmail, "ASSIGN_BATCH_COURSE", "batch_semester_course", saved.getId().toString(), null,
                "Batch " + batch + " -> " + course.getCode());
        return Map.of("id", saved.getId(), "batch", batch, "courseCode", course.getCode());
    }

    @Override
    @Transactional
    public void removeBatchCourse(UUID id, UUID adminId, String adminEmail) {
        batchCourseRepository.deleteById(id);
        auditLogService.log(adminId, adminEmail, "REMOVE_BATCH_COURSE", "batch_semester_course", id.toString(), null, null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getSemesterCourses(UUID semesterId) {
        UUID targetSem = semesterId != null ? semesterId : semesterRepository.findFirstByActiveTrue()
                .orElseThrow(() -> new ResourceNotFoundException("No active semester found.")).getId();
        return semesterCourseRepository.findBySemesterIdOrderByCreatedAtDesc(targetSem).stream().map(sc -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", sc.getId());
            m.put("semesterId", sc.getSemester().getId());
            m.put("courseId", sc.getCourse().getId());
            m.put("courseCode", sc.getCourse().getCode());
            m.put("courseTitle", sc.getCourse().getTitle());
            m.put("isOffered", sc.isOffered());
            return m;
        }).toList();
    }

    @Override
    @Transactional
    public Map<String, Object> toggleSemesterCourse(Map<String, Object> body, UUID adminId, String adminEmail) {
        UUID semesterId = UUID.fromString(str(body.get("semesterId")));
        UUID courseId = UUID.fromString(str(body.get("courseId")));
        boolean offered = Boolean.parseBoolean(String.valueOf(body.getOrDefault("isOffered", true)));

        Semester sem = semesterRepository.findById(semesterId).orElseThrow(() -> new ResourceNotFoundException("Semester not found."));
        Course course = courseRepository.findById(courseId).orElseThrow(() -> new ResourceNotFoundException("Course not found."));

        SemesterCourse sc = semesterCourseRepository.findBySemesterIdAndCourseId(semesterId, courseId)
                .orElse(new SemesterCourse(sem, course, offered));
        sc.setOffered(offered);
        SemesterCourse saved = semesterCourseRepository.save(sc);
        auditLogService.log(adminId, adminEmail, "TOGGLE_SEMESTER_COURSE", "semester_course", saved.getId().toString(), null,
                course.getCode() + " offered=" + offered);
        return Map.of("id", saved.getId(), "semesterId", semesterId, "courseId", courseId, "isOffered", saved.isOffered());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getSpecializationOfferings(UUID semesterId) {
        UUID targetSem = semesterId != null ? semesterId : semesterRepository.findFirstByActiveTrue()
                .orElseThrow(() -> new ResourceNotFoundException("No active semester found.")).getId();
        return specializationOfferingRepository.findBySemesterIdOrderBySpecializationGroupAsc(targetSem).stream().map(so -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", so.getId());
            m.put("semesterId", so.getSemester().getId());
            m.put("specializationGroup", so.getSpecializationGroup());
            m.put("isOffered", so.isOffered());
            return m;
        }).toList();
    }

    @Override
    @Transactional
    public Map<String, Object> upsertSpecializationOffering(Map<String, Object> body, UUID adminId, String adminEmail) {
        UUID semesterId = UUID.fromString(str(body.get("semesterId")));
        String group = str(body.get("specializationGroup"));
        boolean offered = Boolean.parseBoolean(String.valueOf(body.getOrDefault("isOffered", true)));
        if (group.isEmpty()) {
            throw new BusinessValidationException("Specialization group is required.");
        }
        Semester sem = semesterRepository.findById(semesterId).orElseThrow(() -> new ResourceNotFoundException("Semester not found."));
        SpecializationOffering so = specializationOfferingRepository
                .findBySemesterIdAndSpecializationGroupIgnoreCase(semesterId, group)
                .orElse(new SpecializationOffering(sem, group, offered));
        so.setOffered(offered);
        SpecializationOffering saved = specializationOfferingRepository.save(so);
        auditLogService.log(adminId, adminEmail, "UPSERT_SPECIALIZATION_OFFERING", "specialization_offering",
                saved.getId().toString(), null, group + "=" + offered);
        return Map.of("id", saved.getId(), "semesterId", semesterId, "specializationGroup", saved.getSpecializationGroup(), "isOffered", saved.isOffered());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseDto> getAllCourses() {
        return courseRepository.findAllByOrderByCodeAsc().stream().map(c -> new CourseDto(
                c.getId(), c.getCode(), c.getTitle(), c.getCredits(), c.getDepartment(), c.getCategory(),
                c.getTheoryCredits(), c.getLabCredits(), c.getSpecializationGroup(), c.getDescription(), c.isActive(), List.of()
        )).toList();
    }

    @Override
    @Transactional
    public CourseDto createCourse(Map<String, Object> body, UUID adminId, String adminEmail) {
        String code = str(body.get("code")).toUpperCase();
        String title = str(body.get("title"));
        BigDecimal credits = new BigDecimal(String.valueOf(body.getOrDefault("credits", "3.0")));
        String dept = strOrDefault(body.get("department"), "CSE");
        String category = strOrDefault(body.get("category"), "Core");
        String desc = strOrDefault(body.get("description"), "");

        if (courseRepository.findByCodeIgnoreCase(code).isPresent()) {
            throw new BusinessValidationException("Course " + code + " already exists.");
        }
        Course course = new Course(code, title, credits, dept, category, desc);
        course.updateCurriculumDetails(
                decimalOrNull(body.get("theoryCredits")),
                decimalOrNull(body.get("labCredits")),
                strOrDefault(body.get("prerequisiteCodes"), null),
                strOrDefault(body.get("specializationGroup"), null),
                strOrDefault(body.get("variant"), null),
                intOrNull(body.get("level")),
                strOrDefault(body.get("syllabusUrl"), null)
        );
        Course saved = courseRepository.save(course);
        auditLogService.log(adminId, adminEmail, "CREATE_COURSE", "course", saved.getId().toString(), null, code);
        return new CourseDto(saved.getId(), saved.getCode(), saved.getTitle(), saved.getCredits(),
                saved.getDepartment(), saved.getCategory(), saved.getTheoryCredits(), saved.getLabCredits(),
                saved.getSpecializationGroup(), saved.getDescription(), true, List.of());
    }

    @Override
    @Transactional
    public CourseDto updateCourse(UUID courseId, Map<String, Object> body, UUID adminId, String adminEmail) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found."));
        course.updateCourse(
                body.containsKey("title") ? str(body.get("title")) : null,
                body.containsKey("credits") ? new BigDecimal(String.valueOf(body.get("credits"))) : null,
                body.containsKey("department") ? str(body.get("department")) : null,
                body.containsKey("category") ? str(body.get("category")) : null,
                body.containsKey("description") ? str(body.get("description")) : null,
                body.containsKey("active") ? Boolean.parseBoolean(String.valueOf(body.get("active"))) : null
        );
        if (body.containsKey("theoryCredits") || body.containsKey("labCredits") || body.containsKey("prerequisiteCodes")
                || body.containsKey("specializationGroup") || body.containsKey("variant") || body.containsKey("level")) {
            course.updateCurriculumDetails(
                    body.containsKey("theoryCredits") ? decimalOrNull(body.get("theoryCredits")) : course.getTheoryCredits(),
                    body.containsKey("labCredits") ? decimalOrNull(body.get("labCredits")) : course.getLabCredits(),
                    body.containsKey("prerequisiteCodes") ? strOrDefault(body.get("prerequisiteCodes"), null) : course.getPrerequisiteCodes(),
                    body.containsKey("specializationGroup") ? strOrDefault(body.get("specializationGroup"), null) : course.getSpecializationGroup(),
                    body.containsKey("variant") ? strOrDefault(body.get("variant"), null) : course.getVariant(),
                    body.containsKey("level") ? intOrNull(body.get("level")) : course.getLevel(),
                    body.containsKey("syllabusUrl") ? strOrDefault(body.get("syllabusUrl"), null) : course.getSyllabusUrl()
            );
        }
        Course saved = courseRepository.save(course);
        auditLogService.log(adminId, adminEmail, "UPDATE_COURSE", "course", courseId.toString(), null, saved.getCode());
        return new CourseDto(saved.getId(), saved.getCode(), saved.getTitle(), saved.getCredits(),
                saved.getDepartment(), saved.getCategory(), saved.getTheoryCredits(), saved.getLabCredits(),
                saved.getSpecializationGroup(), saved.getDescription(), saved.isActive(), List.of());
    }

    @Override
    @Transactional
    public Map<String, Object> importCourses(List<Map<String, Object>> rows, boolean updateExisting, UUID adminId, String adminEmail) {
        int created = 0;
        int updated = 0;
        int skipped = 0;
        List<Map<String, Object>> rowErrors = new ArrayList<>();

        for (int i = 0; i < rows.size(); i++) {
            Map<String, Object> row = rows.get(i);
            String code = str(row.get("code")).toUpperCase();
            String title = str(row.get("title"));
            if (code.isEmpty() || title.isEmpty()) {
                skipped++;
                rowErrors.add(Map.of("rowIndex", i + 1, "error", "Course code and title are required."));
                continue;
            }
            BigDecimal credits = new BigDecimal(String.valueOf(row.getOrDefault("credits", "3.0")));
            Course existing = courseRepository.findByCodeIgnoreCase(code).orElse(null);
            if (existing != null) {
                if (!updateExisting) {
                    skipped++;
                    continue;
                }
                existing.updateCourse(title, credits, strOrDefault(row.get("department"), existing.getDepartment()),
                        strOrDefault(row.get("category"), existing.getCategory()),
                        strOrDefault(row.get("description"), existing.getDescription()), null);
                courseRepository.save(existing);
                updated++;
                continue;
            }
            Course createdCourse = new Course(code, title, credits,
                    strOrDefault(row.get("department"), "CSE"),
                    strOrDefault(row.get("category"), "Core"),
                    strOrDefault(row.get("description"), ""));
            createdCourse.updateCurriculumDetails(
                    decimalOrNull(row.get("theoryCredits")),
                    decimalOrNull(row.get("labCredits")),
                    strOrDefault(row.get("prerequisiteCodes"), null),
                    strOrDefault(row.get("specializationGroup"), null),
                    strOrDefault(row.get("variant"), null),
                    intOrNull(row.get("level")),
                    strOrDefault(row.get("syllabusUrl"), null)
            );
            courseRepository.save(createdCourse);
            created++;
        }
        auditLogService.log(adminId, adminEmail, "IMPORT_COURSES", "course", "bulk", null,
                "Created: " + created + ", Updated: " + updated + ", Skipped: " + skipped);
        return Map.of("created", created, "updated", updated, "skipped", skipped, "errorCount", rowErrors.size(), "rowErrors", rowErrors);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SectionDto> getSections(UUID semesterId, UUID courseId) {
        UUID targetSem = semesterId != null ? semesterId : semesterRepository.findFirstByActiveTrue()
                .orElseThrow(() -> new ResourceNotFoundException("No active semester found.")).getId();
        List<Section> sections = courseId != null
                ? sectionRepository.findBySemesterIdAndCourseIdOrderBySectionNameAsc(targetSem, courseId)
                : sectionRepository.findBySemesterIdOrderBySectionNameAsc(targetSem);
        return sections.stream().map(CourseServiceImpl::toSectionDto).toList();
    }

    @Override
    @Transactional
    @SuppressWarnings("unchecked")
    public SectionDto createSection(Map<String, Object> body, UUID adminId, String adminEmail) {
        UUID courseId = UUID.fromString(str(body.get("courseId")));
        UUID semesterId = body.get("semesterId") != null && !str(body.get("semesterId")).isEmpty()
                ? UUID.fromString(str(body.get("semesterId")))
                : semesterRepository.findFirstByActiveTrue()
                        .orElseThrow(() -> new ResourceNotFoundException("No active semester found.")).getId();

        Course course = courseRepository.findById(courseId).orElseThrow(() -> new ResourceNotFoundException("Course not found."));
        Semester semester = semesterRepository.findById(semesterId).orElseThrow(() -> new ResourceNotFoundException("Semester not found."));
        String sectionName = str(body.get("sectionName"));
        if (sectionName.isEmpty()) {
            throw new BusinessValidationException("Section name is required.");
        }
        if (sectionRepository.findBySemesterIdAndCourseIdAndSectionNameIgnoreCase(semesterId, courseId, sectionName).isPresent()) {
            throw new BusinessValidationException("Section " + sectionName + " already exists for " + course.getCode() + ".");
        }

        String sectionType = strOrDefault(body.get("sectionType"),
                (course.getTitle().toLowerCase().contains("lab") || course.getCredits().compareTo(new BigDecimal("1.5")) <= 0)
                        ? "LAB" : "THEORY").toUpperCase();
        int defaultCap = "LAB".equals(sectionType) ? 25 : 50;
        int capacity = body.get("capacity") != null ? Integer.parseInt(String.valueOf(body.get("capacity"))) : defaultCap;

        Section parentSection = null;
        if (body.get("parentSectionId") != null && !str(body.get("parentSectionId")).isEmpty()) {
            parentSection = sectionRepository.findById(UUID.fromString(str(body.get("parentSectionId"))))
                    .orElseThrow(() -> new ResourceNotFoundException("Parent theory section not found."));
        }

        List<ScheduleSlot> schedule = parseScheduleSlots((List<Map<String, Object>>) body.get("schedule"));
        Section section = new Section(
                course, semester, sectionName, capacity, 0,
                strOrDefault(body.get("room"), "TBD"),
                strOrDefault(body.get("instructorName"), "TBA"),
                schedule
        );
        section.updateSection(null, null, null, null, sectionType, parentSection, null);
        Section saved = sectionRepository.save(section);
        auditLogService.log(adminId, adminEmail, "CREATE_SECTION", "section", saved.getId().toString(), null,
                course.getCode() + " - " + saved.getSectionName());
        return CourseServiceImpl.toSectionDto(saved);
    }

    @Override
    @Transactional
    @SuppressWarnings("unchecked")
    public SectionDto updateSection(UUID sectionId, Map<String, Object> body, UUID adminId, String adminEmail) {
        Section section = sectionRepository.findById(sectionId)
                .orElseThrow(() -> new ResourceNotFoundException("Section not found."));
        Section parentSection = section.getParentSection();
        if (body.containsKey("parentSectionId")) {
            String rawParent = str(body.get("parentSectionId"));
            parentSection = rawParent.isEmpty() ? null : sectionRepository.findById(UUID.fromString(rawParent))
                    .orElseThrow(() -> new ResourceNotFoundException("Parent theory section not found."));
        }
        List<ScheduleSlot> schedule = body.containsKey("schedule")
                ? parseScheduleSlots((List<Map<String, Object>>) body.get("schedule"))
                : null;
        section.updateSection(
                body.containsKey("sectionName") ? str(body.get("sectionName")) : null,
                body.containsKey("capacity") ? Integer.parseInt(String.valueOf(body.get("capacity"))) : null,
                body.containsKey("room") ? str(body.get("room")) : null,
                body.containsKey("instructorName") ? str(body.get("instructorName")) : null,
                body.containsKey("sectionType") ? str(body.get("sectionType")) : null,
                parentSection,
                schedule
        );
        Section saved = sectionRepository.save(section);
        auditLogService.log(adminId, adminEmail, "UPDATE_SECTION", "section", sectionId.toString(), null, saved.getSectionName());
        return CourseServiceImpl.toSectionDto(saved);
    }

    @Override
    @Transactional
    public void deleteSection(UUID sectionId, UUID adminId, String adminEmail) {
        sectionRepository.deleteById(sectionId);
        auditLogService.log(adminId, adminEmail, "DELETE_SECTION", "section", sectionId.toString(), null, null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getPayments(UUID semesterId) {
        UUID targetSem = semesterId != null ? semesterId : semesterRepository.findFirstByActiveTrue()
                .orElseThrow(() -> new ResourceNotFoundException("No active semester found.")).getId();
        return paymentClearanceRepository.findBySemesterIdOrderByUpdatedAtDesc(targetSem).stream().map(p -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", p.getId());
            m.put("studentId", p.getStudent().getId());
            m.put("studentName", p.getStudent().getFullName());
            m.put("studentDiuId", p.getStudent().getStudentId());
            m.put("studentBatch", p.getStudent().getBatch());
            m.put("semesterId", p.getSemester().getId());
            m.put("status", p.getStatus().getDbValue());
            m.put("referenceCode", p.getReferenceCode());
            m.put("notes", p.getNotes());
            m.put("verifiedAt", p.getVerifiedAt());
            return m;
        }).toList();
    }

    @Override
    @Transactional
    public Map<String, Object> updatePaymentClearance(Map<String, Object> body, UUID adminId, String adminEmail) {
        UUID studentId = UUID.fromString(str(body.get("studentId")));
        UUID semesterId = body.get("semesterId") != null && !str(body.get("semesterId")).isEmpty()
                ? UUID.fromString(str(body.get("semesterId")))
                : semesterRepository.findFirstByActiveTrue()
                        .orElseThrow(() -> new ResourceNotFoundException("No active semester found.")).getId();
        PaymentStatus status = PaymentStatus.fromDbValue(str(body.get("status")));
        String ref = strOrDefault(body.get("referenceCode"), null);
        String notes = strOrDefault(body.get("notes"), null);

        Student student = studentRepository.findById(studentId).orElseThrow(() -> new ResourceNotFoundException("Student not found."));
        Semester semester = semesterRepository.findById(semesterId).orElseThrow(() -> new ResourceNotFoundException("Semester not found."));

        PaymentClearance existing = paymentClearanceRepository.findByStudentIdAndSemesterId(studentId, semesterId).orElse(null);
        PaymentStatus prevStatus = existing != null ? existing.getStatus() : null;
        PaymentClearance pc = existing != null ? existing : new PaymentClearance(student, semester, status, ref, notes, adminId);
        pc.updateClearance(status, ref, notes, adminId);
        PaymentClearance saved = paymentClearanceRepository.save(pc);

        paymentClearanceAuditRepository.save(new PaymentClearanceAudit(
                student, semester, prevStatus, status, adminId, adminEmail, notes
        ));
        auditLogService.logWithSnapshot(adminId, adminEmail, "UPDATE_PAYMENT_CLEARANCE", "payment_clearance",
                saved.getId().toString(), status.getDbValue(), student.getStudentId(),
                prevStatus != null ? Map.of("status", prevStatus.getDbValue()) : null,
                Map.of("status", status.getDbValue()));
        return Map.of("id", saved.getId(), "studentId", studentId, "status", saved.getStatus().getDbValue());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getPaymentAudit(UUID studentId, UUID semesterId) {
        List<PaymentClearanceAudit> logs = (studentId != null && semesterId != null)
                ? paymentClearanceAuditRepository.findByStudentIdAndSemesterIdOrderByCreatedAtDesc(studentId, semesterId)
                : paymentClearanceAuditRepository.findTop100ByOrderByCreatedAtDesc();
        return logs.stream().map(a -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", a.getId());
            m.put("studentId", a.getStudent().getId());
            m.put("studentName", a.getStudent().getFullName());
            m.put("studentDiuId", a.getStudent().getStudentId());
            m.put("semesterId", a.getSemester().getId());
            m.put("previousStatus", a.getPreviousStatus() != null ? a.getPreviousStatus().getDbValue() : null);
            m.put("newStatus", a.getNewStatus().getDbValue());
            m.put("actorEmail", a.getActorEmail());
            m.put("notes", a.getNotes());
            m.put("createdAt", a.getCreatedAt());
            return m;
        }).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RegistrationApplicationResponse> getAllRegistrations() {
        return registrationRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(registrationMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public void deleteRegistration(UUID registrationId, UUID adminId, String adminEmail) {
        Registration reg = registrationRepository.findByIdForUpdate(registrationId)
                .orElseThrow(() -> new ResourceNotFoundException("Registration application not found."));
        if (reg.getStatus() == ApplicationStatus.APPROVED) {
            List<UUID> sectionIds = reg.getItems().stream()
                    .filter(item -> !"dropped".equalsIgnoreCase(item.getStatus()))
                    .map(RegistrationItem::getSection)
                    .filter(java.util.Objects::nonNull)
                    .map(Section::getId)
                    .distinct()
                    .sorted()
                    .toList();
            if (!sectionIds.isEmpty()) {
                List<Section> sections = sectionRepository.findAllByIdInForUpdate(sectionIds);
                sections.forEach(Section::decrementEnrolledCount);
                sectionRepository.saveAll(sections);
            }
        }
        registrationRepository.delete(reg);
        auditLogService.log(adminId, adminEmail, "DELETE_REGISTRATION", "registration", registrationId.toString(), "Admin removal", null);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> getAuthorizedEmails() {
        return authorizedEmailRepository.findAllByOrderByCreatedAtDesc().stream().map(e -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", e.getId());
            m.put("userId", e.getUser().getId());
            m.put("userName", e.getUser().getFullName());
            m.put("userRole", e.getUser().getRole().getDbValue());
            m.put("email", e.getEmail());
            m.put("emailType", e.getEmailType());
            m.put("isActive", e.isActive());
            m.put("reason", e.getReason());
            m.put("authorizedAt", e.getAuthorizedAt());
            return m;
        }).toList();
    }

    @Override
    @Transactional
    public Map<String, Object> authorizeEmail(Map<String, Object> body, UUID adminId, String adminEmail) {
        UUID userId = UUID.fromString(str(body.get("userId")));
        String email = str(body.get("email")).toLowerCase();
        String emailType = strOrDefault(body.get("emailType"), "alternative_personal");
        String reason = strOrDefault(body.get("reason"), "Admin exception");

        if (email.isEmpty() || !email.contains("@")) {
            throw new BusinessValidationException("A valid email address is required.");
        }
        if (!VALID_EMAIL_TYPES.contains(emailType)) {
            throw new BusinessValidationException("Invalid emailType. Allowed: " + VALID_EMAIL_TYPES);
        }
        if (authorizedEmailRepository.findByEmailIgnoreCase(email).isPresent()) {
            throw new BusinessValidationException("Email " + email + " is already in the authorization registry.");
        }
        BaseUser user = baseUserRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Target user not found."));
        AuthorizedEmail saved = authorizedEmailRepository.save(new AuthorizedEmail(user, email, emailType, reason, adminId));
        auditLogService.log(adminId, adminEmail, "AUTHORIZE_EMAIL", "authorized_email", saved.getId().toString(), reason, email);
        return Map.of("id", saved.getId(), "email", saved.getEmail(), "isActive", saved.isActive());
    }

    @Override
    @Transactional
    public Map<String, Object> toggleAuthorizedEmail(UUID id, UUID adminId, String adminEmail) {
        AuthorizedEmail record = authorizedEmailRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Authorized email record not found."));
        record.setActive(!record.isActive());
        authorizedEmailRepository.save(record);
        auditLogService.log(adminId, adminEmail, record.isActive() ? "REACTIVATE_EMAIL" : "DEACTIVATE_EMAIL",
                "authorized_email", id.toString(), null, record.getEmail());
        return Map.of("id", record.getId(), "email", record.getEmail(), "isActive", record.isActive());
    }

    @Override
    @Transactional
    public void revokeAuthorizedEmail(UUID id, UUID adminId, String adminEmail) {
        authorizedEmailRepository.deleteById(id);
        auditLogService.log(adminId, adminEmail, "REVOKE_EMAIL", "authorized_email", id.toString(), null, null);
    }

    private static Map<String, Object> toAdvisorMap(Advisor a) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", a.getId());
        m.put("fullName", a.getFullName());
        m.put("email", a.getEmail());
        m.put("facultyId", a.getFacultyId());
        m.put("department", a.getDepartment());
        m.put("designation", a.getDesignation());
        m.put("roomNumber", a.getRoomNumber());
        m.put("schedule", a.getConsultationHours());
        m.put("phone", a.getPhone());
        m.put("active", a.isActive());
        return m;
    }

    private static Map<String, Object> toRuleMap(AdvisorAssignmentRule r) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", r.getId());
        m.put("advisorId", r.getAdvisor().getId());
        m.put("advisorName", r.getAdvisor().getFullName());
        m.put("semesterId", r.getSemester().getId());
        m.put("semesterLabel", r.getSemester().getDisplayLabel());
        m.put("batch", r.getBatchCode());
        m.put("rawExpression", r.getRawExpression());
        m.put("allInBatch", r.isAllInBatch());
        m.put("active", r.isActive());
        return m;
    }

    private static String str(Object o) {
        return o == null ? "" : String.valueOf(o).trim();
    }

    private static String strOrDefault(Object o, String def) {
        String s = str(o);
        return s.isEmpty() ? def : s;
    }

    private static BigDecimal decimalOrNull(Object o) {
        String s = str(o);
        return s.isEmpty() ? null : new BigDecimal(s);
    }

    private static Integer intOrNull(Object o) {
        String s = str(o);
        return s.isEmpty() ? null : Integer.parseInt(s);
    }

    private static List<ScheduleSlot> parseScheduleSlots(List<Map<String, Object>> rawSlots) {
        if (rawSlots == null || rawSlots.isEmpty()) {
            return new ArrayList<>();
        }
        List<ScheduleSlot> slots = new ArrayList<>();
        for (Map<String, Object> raw : rawSlots) {
            slots.add(new ScheduleSlot(
                    str(raw.get("day")),
                    str(raw.get("start_time")),
                    str(raw.get("end_time")),
                    str(raw.get("room"))
            ));
        }
        return slots;
    }
}
