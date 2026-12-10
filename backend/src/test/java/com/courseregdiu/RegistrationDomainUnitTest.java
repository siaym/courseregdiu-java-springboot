package com.courseregdiu;

import com.courseregdiu.advisor.entity.Advisor;
import com.courseregdiu.common.exception.InvalidApplicationStateException;
import com.courseregdiu.course.entity.Course;
import com.courseregdiu.course.entity.Semester;
import com.courseregdiu.enums.ApplicationStatus;
import com.courseregdiu.enums.CourseType;
import com.courseregdiu.enums.SemesterSeason;
import com.courseregdiu.enums.UserRole;
import com.courseregdiu.registration.entity.Registration;
import com.courseregdiu.registration.entity.RegistrationItem;
import com.courseregdiu.student.entity.Student;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RegistrationDomainUnitTest {

    @Test
    void registration_encapsulatesStateTransitionsAndOwnership() {
        UUID studentId = UUID.randomUUID();
        UUID advisorId = UUID.randomUUID();

        Advisor advisor = new Advisor("Dr. Rahman", "rahman@diu.edu.bd", "hash", "CSE", "FAC-01", "Assoc. Prof", "AB4-412", "Sun 10-1");
        ReflectionTestUtils.setField(advisor, "id", advisorId);

        Student student = new Student("Siyam", "siyam@diu.edu.bd", "hash", "CSE", "222-15-5001", "60", new BigDecimal("3.80"), 90, advisor);
        ReflectionTestUtils.setField(student, "id", studentId);

        Semester semester = new Semester("271", "Spring 2027", 2027, SemesterSeason.SPRING, true);
        Course course = new Course("CSE215", "OOP", new BigDecimal("3.0"), "CSE", "Core", "Java OOP");

        Registration reg = new Registration(student, semester, advisor);
        assertThat(reg.isOwnedByStudent(studentId)).isTrue();
        assertThat(reg.isOwnedByStudent(UUID.randomUUID())).isFalse();
        assertThat(reg.isAccessibleByAdvisor(advisorId)).isTrue();
        assertThat(reg.isAccessibleByAdvisor(UUID.randomUUID())).isFalse();

        assertThatThrownBy(() -> reg.approve("looks good"))
                .isInstanceOf(InvalidApplicationStateException.class);

        RegistrationItem item = new RegistrationItem(course, null, CourseType.GENERAL);
        reg.submitForReview(advisor, "60_A", "60_A", true, "REG-1001", List.of(item));
        assertThat(reg.getStatus()).isEqualTo(ApplicationStatus.PENDING_ADVISOR);

        assertThatThrownBy(() -> reg.validateTransition(ApplicationStatus.APPROVED, UserRole.STUDENT))
                .isInstanceOf(InvalidApplicationStateException.class);

        reg.approve("Approved");
        assertThat(reg.getStatus()).isEqualTo(ApplicationStatus.APPROVED);

        assertThatThrownBy(reg::withdrawToDraft)
                .isInstanceOf(InvalidApplicationStateException.class);
        assertThatThrownBy(() -> reg.reject("Too late"))
                .isInstanceOf(InvalidApplicationStateException.class);
    }
}
