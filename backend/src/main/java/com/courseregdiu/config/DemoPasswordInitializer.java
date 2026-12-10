package com.courseregdiu.config;

import com.courseregdiu.admin.entity.Admin;
import com.courseregdiu.admin.repository.AdminRepository;
import com.courseregdiu.advisor.entity.Advisor;
import com.courseregdiu.advisor.entity.AdvisorAssignmentRule;
import com.courseregdiu.advisor.repository.AdvisorAssignmentRuleRepository;
import com.courseregdiu.advisor.repository.AdvisorRepository;
import com.courseregdiu.auth.entity.AuthorizedEmail;
import com.courseregdiu.auth.repository.AuthorizedEmailRepository;
import com.courseregdiu.course.entity.Batch;
import com.courseregdiu.course.entity.BatchSemesterCourse;
import com.courseregdiu.course.entity.Course;
import com.courseregdiu.course.entity.Department;
import com.courseregdiu.course.entity.ScheduleSlot;
import com.courseregdiu.course.entity.Section;
import com.courseregdiu.course.entity.Semester;
import com.courseregdiu.course.repository.BatchRepository;
import com.courseregdiu.course.repository.BatchSemesterCourseRepository;
import com.courseregdiu.course.repository.CourseRepository;
import com.courseregdiu.course.repository.DepartmentRepository;
import com.courseregdiu.course.repository.SectionRepository;
import com.courseregdiu.course.repository.SemesterRepository;
import com.courseregdiu.enums.CourseType;
import com.courseregdiu.enums.PaymentStatus;
import com.courseregdiu.enums.SemesterSeason;
import com.courseregdiu.registration.entity.PaymentClearance;
import com.courseregdiu.registration.entity.Registration;
import com.courseregdiu.registration.entity.RegistrationItem;
import com.courseregdiu.registration.repository.PaymentClearanceRepository;
import com.courseregdiu.registration.repository.RegistrationRepository;
import com.courseregdiu.settings.entity.SystemSetting;
import com.courseregdiu.settings.repository.SystemSettingRepository;
import com.courseregdiu.settings.service.SystemSettingService;
import com.courseregdiu.student.entity.Student;
import com.courseregdiu.student.repository.StudentRepository;
import com.courseregdiu.user.repository.BaseUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

/**
 * Seeds independent demo records across all modules (Admin, Advisors, Students, Departments,
 * Batches, Semesters, Courses, Sections, Assignment Rules, Payment Clearances, Settings)
 * when the standalone CourseRegDIU database is empty.
 */
@Component
@ConditionalOnProperty(name = "app.demo.seed-enabled", havingValue = "true")
public class DemoPasswordInitializer implements CommandLineRunner {

    private final BaseUserRepository baseUserRepository;
    private final AdminRepository adminRepository;
    private final AdvisorRepository advisorRepository;
    private final StudentRepository studentRepository;
    private final DepartmentRepository departmentRepository;
    private final BatchRepository batchRepository;
    private final SemesterRepository semesterRepository;
    private final CourseRepository courseRepository;
    private final SectionRepository sectionRepository;
    private final BatchSemesterCourseRepository batchSemesterCourseRepository;
    private final AdvisorAssignmentRuleRepository ruleRepository;
    private final PaymentClearanceRepository paymentClearanceRepository;
    private final AuthorizedEmailRepository authorizedEmailRepository;
    private final SystemSettingRepository systemSettingRepository;
    private final RegistrationRepository registrationRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.demo.default-password:DiuDemo@2026}")
    private String defaultDemoPassword;

    public DemoPasswordInitializer(
            BaseUserRepository baseUserRepository,
            AdminRepository adminRepository,
            AdvisorRepository advisorRepository,
            StudentRepository studentRepository,
            DepartmentRepository departmentRepository,
            BatchRepository batchRepository,
            SemesterRepository semesterRepository,
            CourseRepository courseRepository,
            SectionRepository sectionRepository,
            BatchSemesterCourseRepository batchSemesterCourseRepository,
            AdvisorAssignmentRuleRepository ruleRepository,
            PaymentClearanceRepository paymentClearanceRepository,
            AuthorizedEmailRepository authorizedEmailRepository,
            SystemSettingRepository systemSettingRepository,
            RegistrationRepository registrationRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.baseUserRepository = baseUserRepository;
        this.adminRepository = adminRepository;
        this.advisorRepository = advisorRepository;
        this.studentRepository = studentRepository;
        this.departmentRepository = departmentRepository;
        this.batchRepository = batchRepository;
        this.semesterRepository = semesterRepository;
        this.courseRepository = courseRepository;
        this.sectionRepository = sectionRepository;
        this.batchSemesterCourseRepository = batchSemesterCourseRepository;
        this.ruleRepository = ruleRepository;
        this.paymentClearanceRepository = paymentClearanceRepository;
        this.authorizedEmailRepository = authorizedEmailRepository;
        this.systemSettingRepository = systemSettingRepository;
        this.registrationRepository = registrationRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (baseUserRepository.count() > 0) {
            return;
        }

        String encodedPassword = passwordEncoder.encode(defaultDemoPassword);

        departmentRepository.save(new Department("CSE", "Computer Science and Engineering", "Faculty of Science & IT"));
        departmentRepository.save(new Department("SWE", "Software Engineering", "Faculty of Science & IT"));

        batchRepository.save(new Batch("Batch 60 (CSE)", "60", "CSE"));
        batchRepository.save(new Batch("Batch 61 (CSE)", "61", "CSE"));

        Admin admin = adminRepository.save(new Admin(
                "Registrar Admin",
                "admin@diu.edu.bd",
                encodedPassword,
                "CSE",
                "ADM-001",
                "Registrar System Administrator"
        ));

        systemSettingRepository.save(new SystemSetting(
                SystemSettingService.KEY_EMAIL_AUTH_ENABLED, "true",
                "Toggle email/password authentication alongside Google OAuth", admin.getId()));
        systemSettingRepository.save(new SystemSetting(
                SystemSettingService.KEY_DEMO_BYPASS_ENABLED, "true",
                "Toggle development demo mode", admin.getId()));

        Advisor advisor1 = advisorRepository.save(new Advisor(
                "Dr. Rahman Ahmed",
                "rahman.cse@diu.edu.bd",
                encodedPassword,
                "CSE",
                "FAC-CSE-014",
                "Associate Professor & Academic Advisor",
                "AB4-412",
                "Sun & Tue 10:00 AM - 01:00 PM"
        ));
        advisor1.updatePhone("+8801711000014");
        advisorRepository.save(advisor1);

        Advisor advisor2 = advisorRepository.save(new Advisor(
                "Prof. Farhana Yasmin",
                "farhana.cse@diu.edu.bd",
                encodedPassword,
                "CSE",
                "FAC-CSE-021",
                "Assistant Professor & Academic Advisor",
                "AB4-308",
                "Mon & Wed 11:00 AM - 02:00 PM"
        ));

        authorizedEmailRepository.save(new AuthorizedEmail(
                advisor1, "dr.rahman.ahmed@gmail.com", "advisor_authorized",
                "Authorized personal faculty backup email", admin.getId()
        ));

        Student student1 = new Student(
                "Siyam Hossain",
                "siyam222-15-5001@diu.edu.bd",
                encodedPassword,
                "CSE",
                "222-15-5001",
                "60",
                new BigDecimal("3.78"),
                96,
                advisor1
        );
        student1.updatePhone("+8801711005001");
        studentRepository.save(student1);

        Student student2 = new Student(
                "Nusrat Jahan",
                "nusrat222-15-5002@diu.edu.bd",
                encodedPassword,
                "CSE",
                "222-15-5002",
                "60",
                new BigDecimal("3.65"),
                93,
                advisor1
        );
        student2.updatePhone("+8801711005002");
        studentRepository.save(student2);

        Student student3 = new Student(
                "Tanvir Mahmud",
                "tanvir222-15-5003@diu.edu.bd",
                encodedPassword,
                "CSE",
                "222-15-5003",
                "61",
                new BigDecimal("3.42"),
                78,
                advisor2
        );
        studentRepository.save(student3);

        Semester fall2026 = new Semester("263", "Fall 2026", 2026, SemesterSeason.FALL, false);
        semesterRepository.save(fall2026);

        Semester spring2027 = new Semester("271", "Spring 2027", 2027, SemesterSeason.SPRING, true);
        spring2027.setRegistrationStartsAt(OffsetDateTime.now().minusDays(7));
        spring2027.setRegistrationEndsAt(OffsetDateTime.now().plusDays(21));
        spring2027 = semesterRepository.save(spring2027);

        ruleRepository.save(new AdvisorAssignmentRule(
                advisor1, spring2027, "60", "222-15-5001 to 222-15-5050",
                "222-15-", 5001, 5050, null, false
        ));
        ruleRepository.save(new AdvisorAssignmentRule(
                advisor2, spring2027, "61", "All",
                null, null, null, null, true
        ));

        paymentClearanceRepository.save(new PaymentClearance(
                student1, spring2027, PaymentStatus.CLEARED, "PAY-2027-5001", "Tuition cleared", admin.getId()));
        paymentClearanceRepository.save(new PaymentClearance(
                student2, spring2027, PaymentStatus.CLEARED, "PAY-2027-5002", "Tuition cleared", admin.getId()));

        Course oop = courseRepository.save(new Course(
                "CSE215", "Object Oriented Programming", new BigDecimal("3.0"), "CSE", "Core",
                "Encapsulation, inheritance, polymorphism, interfaces, and exception handling in Java."));
        Course oopLab = courseRepository.save(new Course(
                "CSE216", "Object Oriented Programming Lab", new BigDecimal("1.5"), "CSE", "Core",
                "Hands-on Java OOP and Spring Boot lab exercises."));
        Course dbms = courseRepository.save(new Course(
                "CSE311", "Database Management Systems", new BigDecimal("3.0"), "CSE", "Core",
                "Relational algebra, SQL, normalization, transactions, and indexing."));
        Course algo = courseRepository.save(new Course(
                "CSE225", "Data Structures and Algorithms", new BigDecimal("3.0"), "CSE", "Core",
                "Trees, graphs, dynamic programming, and greedy algorithms."));
        Course ai = courseRepository.save(new Course(
                "CSE411", "Artificial Intelligence", new BigDecimal("3.0"), "CSE", "Major Elective",
                "Search algorithms, knowledge representation, and machine learning foundations."));

        for (Course c : List.of(oop, oopLab, dbms, algo)) {
            batchSemesterCourseRepository.save(new BatchSemesterCourse(spring2027, "60", c));
        }

        Section secOop = sectionRepository.save(new Section(
                oop, spring2027, "60_A", 40, 24, "AB4-501", "Dr. Rahman Ahmed",
                List.of(
                        new ScheduleSlot("Sunday", "08:30", "10:00", "AB4-501"),
                        new ScheduleSlot("Tuesday", "08:30", "10:00", "AB4-501")
                )
        ));
        Section secOopLab = sectionRepository.save(new Section(
                oopLab, spring2027, "60_A", 25, 18, "CS-Lab 2", "Dr. Rahman Ahmed",
                List.of(new ScheduleSlot("Wednesday", "11:30", "14:00", "CS-Lab 2"))
        ));
        sectionRepository.save(new Section(
                dbms, spring2027, "60_A", 40, 30, "AB4-302", "Prof. Karim Uddin",
                List.of(
                        new ScheduleSlot("Monday", "10:00", "11:30", "AB4-302"),
                        new ScheduleSlot("Wednesday", "10:00", "11:30", "AB4-302")
                )
        ));
        sectionRepository.save(new Section(
                algo, spring2027, "60_B", 40, 22, "AB4-204", "Prof. Farhana Yasmin",
                List.of(new ScheduleSlot("Thursday", "08:30", "11:30", "AB4-204"))
        ));
        sectionRepository.save(new Section(
                ai, spring2027, "61_A", 40, 15, "AB4-605", "Dr. Mahmud Hasan",
                List.of(new ScheduleSlot("Tuesday", "13:30", "16:30", "AB4-605"))
        ));

        Registration pastReg = new Registration(student1, fall2026, advisor1);
        pastReg.submitForReview(
                advisor1, "59_A", "60_A", true, "REG-2026-FA-1024",
                List.of(
                        new RegistrationItem(oop, secOop, CourseType.GENERAL),
                        new RegistrationItem(oopLab, secOopLab, CourseType.GENERAL)
                )
        );
        pastReg.approve("Completed Fall 2026 advising.");
        registrationRepository.save(pastReg);
    }
}
