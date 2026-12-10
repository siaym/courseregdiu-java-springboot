package com.courseregdiu.student.repository;

import com.courseregdiu.student.entity.Student;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StudentRepository extends JpaRepository<Student, UUID> {

    @EntityGraph(attributePaths = {"advisor"})
    Optional<Student> findWithAdvisorById(UUID id);

    List<Student> findByAdvisorIdOrderByStudentIdAsc(UUID advisorId);
    Optional<Student> findByStudentId(String studentId);
    List<Student> findAllByOrderByStudentIdAsc();
}
