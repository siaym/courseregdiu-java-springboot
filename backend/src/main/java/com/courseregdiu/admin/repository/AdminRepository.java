package com.courseregdiu.admin.repository;

import com.courseregdiu.admin.entity.Admin;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface AdminRepository extends JpaRepository<Admin, UUID> {
    Optional<Admin> findByAdminCodeIgnoreCase(String adminCode);
}
