package com.courseregdiu.course.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "departments")
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    @Column(name = "name", nullable = false, length = 160)
    private String name;

    @Column(name = "faculty", nullable = false, length = 160)
    private String faculty;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt = OffsetDateTime.now();

    protected Department() {
    }

    public Department(String code, String name, String faculty) {
        this.code = code.trim().toUpperCase();
        this.name = name.trim();
        this.faculty = faculty.trim();
        this.createdAt = OffsetDateTime.now();
    }

    public UUID getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public String getFaculty() { return faculty; }
    public OffsetDateTime getCreatedAt() { return createdAt; }

    public void update(String name, String faculty) {
        if (name != null && !name.isBlank()) this.name = name.trim();
        if (faculty != null && !faculty.isBlank()) this.faculty = faculty.trim();
    }
}
