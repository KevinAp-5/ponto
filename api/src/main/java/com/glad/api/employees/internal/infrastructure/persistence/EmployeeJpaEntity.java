package com.glad.api.employees.internal.infrastructure.persistence;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "employees")
public class EmployeeJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "registration_number", nullable = false, updatable = false, unique = true)
    private String registrationNumber;

    @Column(name = "position")
    private String position;

    @Column(name = "post_id", nullable = false)
    private UUID postId;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected EmployeeJpaEntity() {
    }

    public EmployeeJpaEntity(
            UUID id,
            String name,
            String registrationNumber,
            String position,
            UUID postId,
            boolean active,
            Instant createdAt,
            Instant updatedAt) {

        this.id = id;
        this.name = name;
        this.registrationNumber = registrationNumber;
        this.position = position;
        this.postId = postId;
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public String getPosition() {
        return position;
    }

    public UUID getPostId() {
        return postId;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
