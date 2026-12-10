package com.courseregdiu.course.repository;

import com.courseregdiu.course.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DepartmentRepository extends JpaRepository<Department, UUID> {
    Optional<Department> findByCodeIgnoreCase(String code);
    List<Department> findAllByOrderByCodeAsc();
}
