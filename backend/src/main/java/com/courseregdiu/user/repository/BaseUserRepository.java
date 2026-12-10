package com.courseregdiu.user.repository;

import com.courseregdiu.user.entity.BaseUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface BaseUserRepository extends JpaRepository<BaseUser, UUID> {
    Optional<BaseUser> findByEmailIgnoreCase(String email);
}
