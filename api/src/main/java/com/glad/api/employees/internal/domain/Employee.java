package com.glad.api.employees.internal.domain;

import java.time.LocalDateTime;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "employees")
@Getter

public class Employee {

    protected Employee() {}

    public Employee (String name, String registrationNumber, String position, UUID postId) {
        this.name = name;
        this.registrationNumber = registrationNumber;
        this.position = position;
        this.postId = postId;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", columnDefinition = "uuid", updatable = false, nullable = false)
    @Setter(AccessLevel.NONE)
    private UUID id;

    @Column(name = "name", nullable = false, updatable = true)
    private String name;

    @Column(name = "registration_number", nullable = false, updatable = false, unique = true)
    @Setter(AccessLevel.NONE)
    private String registrationNumber;

    @Column(name = "position", nullable = true, updatable = true)
    private String position;

    @Column(nullable = false, updatable = true)
    private boolean active = true;

    @Column(name = "post_id", nullable = false)
    private UUID postId;

    @Column(name = "created_at", nullable = false)
    @Setter(AccessLevel.NONE)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    @Setter(AccessLevel.NONE)
    private LocalDateTime updatedAt;

    @PrePersist
    void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public void rename(@NotBlank @NotNull String name) {
        this.name = name;
    }

    public void changePosition(@NotBlank @NotNull String position) {
        this.position = position;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public void changePost(UUID postId) {
        this.postId = postId;
    }
}
