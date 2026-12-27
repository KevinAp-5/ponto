package com.glad.api.posts.internal.domain;

import java.time.Instant;
import java.util.UUID;

public class Post {

    private final UUID id;

    private String name;

    private String location;

    private boolean active;

    private final Instant createdAt;

    private Instant updatedAt;

    private Post(
            UUID id,
            String name,
            String location,
            boolean active,
            Instant createdAt,
            Instant updatedAt
        ) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public boolean isActive() {
        return active;
    }

    public static Post create(String name, String location) {
        return new Post(UUID.randomUUID(), name, location, true, Instant.now(), Instant.now());
    }

    public static Post restore (UUID id, String name, String location, boolean active, Instant createdAt, Instant updatedAt) {
        Post post = new Post(id, name, location, active, createdAt, updatedAt);
        return post;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public void deactivate(Instant now) {
        this.active = false;
        this.updatedAt = now;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
