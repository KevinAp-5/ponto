package com.glad.api.posts.internal.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class PostTest {

    @Test
    void createInitializesActivePost() {
        Post post = Post.create("Main Post", "Building A");

        assertNotNull(post.getId());
        assertEquals("Main Post", post.getName());
        assertEquals("Building A", post.getLocation());
        assertTrue(post.isActive());
        assertNotNull(post.getCreatedAt());
        assertNotNull(post.getUpdatedAt());
    }

    @Test
    void restorePreservesPersistedState() {
        UUID id = UUID.randomUUID();
        Instant createdAt = Instant.parse("2026-01-01T10:00:00Z");
        Instant updatedAt = Instant.parse("2026-01-01T11:00:00Z");

        Post post = Post.restore(id, "Main Post", "Building A", false, createdAt, updatedAt);

        assertEquals(id, post.getId());
        assertFalse(post.isActive());
        assertEquals(createdAt, post.getCreatedAt());
        assertEquals(updatedAt, post.getUpdatedAt());
    }

    @Test
    void deactivateUpdatesStateAndTimestamp() {
        Post post = Post.create("Main Post", "Building A");
        Instant now = Instant.parse("2026-01-01T12:00:00Z");

        post.deactivate(now);

        assertFalse(post.isActive());
        assertEquals(now, post.getUpdatedAt());
    }
}
