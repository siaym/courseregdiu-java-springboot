package com.courseregdiu.auth.repository;

import com.courseregdiu.auth.entity.AuthorizedEmail;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AuthorizedEmailRepository extends JpaRepository<AuthorizedEmail, UUID> {
    @EntityGraph(attributePaths = {"user"})
    Optional<AuthorizedEmail> findByEmailIgnoreCase(String email);

    @EntityGraph(attributePaths = {"user"})
    List<AuthorizedEmail> findByUserId(UUID userId);

    @EntityGraph(attributePaths = {"user"})
    List<AuthorizedEmail> findAllByOrderByCreatedAtDesc();
}
