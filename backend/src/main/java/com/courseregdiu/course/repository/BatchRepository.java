package com.courseregdiu.course.repository;

import com.courseregdiu.course.entity.Batch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BatchRepository extends JpaRepository<Batch, UUID> {
    Optional<Batch> findByCodeIgnoreCase(String code);
    List<Batch> findAllByOrderByCodeAsc();
}
