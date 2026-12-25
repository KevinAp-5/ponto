package com.glad.api.employees.internal.domain;

import java.time.Instant;
import java.util.UUID;

public class Employee {

    private final UUID id;
    private final String registrationNumber;

    private String name;
    private String position;
    private UUID postId;
    private boolean active;

    private final Instant createdAt;
    private Instant updatedAt;

    private Employee(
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

    public static Employee create(
            String name,
            String registrationNumber,
            String position,
            UUID postId,
            Instant now) {

        return new Employee(
                UUID.randomUUID(),
                name,
                registrationNumber,
                position,
                postId,
                true,
                now,
                now);
    }

    public static Employee restore(
            UUID id,
            String name,
            String registrationNumber,
            String position,
            UUID postId,
            boolean active,
            Instant createdAt,
            Instant updatedAt) {

        return new Employee(
                id,
                name,
                registrationNumber,
                position,
                postId,
                active,
                createdAt,
                updatedAt);
    }

    public void rename(String name, Instant now) {
        this.name = name;
        this.updatedAt = now;
    }

    public void changePosition(String position, Instant now) {
        this.position = position;
        this.updatedAt = now;
    }

    public void changePost(UUID postId, Instant now) {
        this.postId = postId;
        this.updatedAt = now;
    }

    public void deactivate(Instant now) {
        this.active = false;
        this.updatedAt = now;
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
