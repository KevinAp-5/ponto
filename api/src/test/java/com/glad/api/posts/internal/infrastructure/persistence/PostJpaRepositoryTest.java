package com.glad.api.posts.internal.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

@DataJpaTest
class PostJpaRepositoryTest {

    private static final Instant CREATED_AT = Instant.parse("2026-01-01T10:00:00Z");
    private static final Instant UPDATED_AT = Instant.parse("2026-01-01T11:00:00Z");

    @Autowired
    private PostJpaRepository repository;

    @Test
    void saveAndFindByNamePersistsAllFields() {
        PostJpaEntity entity = entity(UUID.randomUUID(), true);

        repository.saveAndFlush(entity);
        PostJpaEntity persisted = repository.findByName("Main Post").orElseThrow();

        assertEquals(entity.getId(), persisted.getId());
        assertEquals(entity.getName(), persisted.getName());
        assertEquals(entity.getLocation(), persisted.getLocation());
        assertEquals(entity.isActive(), persisted.isActive());
        assertEquals(entity.getCreatedAt(), persisted.getCreatedAt());
        assertEquals(entity.getUpdatedAt(), persisted.getUpdatedAt());
    }

    @Test
    void findAllByActiveTrueReturnsOnlyActivePosts() {
        repository.saveAllAndFlush(java.util.List.of(
                entity(UUID.randomUUID(), true),
                entity(UUID.randomUUID(), false)));

        assertEquals(1, repository.findAllByActiveTrue().size());
        assertTrue(repository.findAllByActiveTrue().get(0).isActive());
    }

    @Test
    void findByIdAndActiveTrueAppliesBothFilters() {
        UUID activeId = UUID.randomUUID();
        UUID inactiveId = UUID.randomUUID();
        repository.saveAllAndFlush(java.util.List.of(
                entity(activeId, true),
                entity(inactiveId, false)));

        assertTrue(repository.findByIdAndActiveTrue(activeId).isPresent());
        assertFalse(repository.findByIdAndActiveTrue(inactiveId).isPresent());
    }

    @Test
    void findByNameReturnsEmptyWhenPostDoesNotExist() {
        assertFalse(repository.findByName("Missing").isPresent());
    }

    @Test
    void findByIdReturnsEmptyWhenPostDoesNotExist() {
        assertFalse(repository.findById(UUID.randomUUID()).isPresent());
    }

    @Test
    void findAllByActiveTrueReturnsEmptyList() {
        assertTrue(repository.findAllByActiveTrue().isEmpty());
    }

    @Test
    void saveUpdatesExistingPost() {
        UUID id = UUID.randomUUID();
        repository.saveAndFlush(entity(id, true));

        PostJpaEntity updated = new PostJpaEntity(
                id,
                "Renamed Post",
                "Building B",
                false,
                CREATED_AT,
                UPDATED_AT);
        repository.saveAndFlush(updated);

        PostJpaEntity persisted = repository.findById(id).orElseThrow();
        assertEquals("Renamed Post", persisted.getName());
        assertEquals("Building B", persisted.getLocation());
        assertFalse(persisted.isActive());
    }

    private PostJpaEntity entity(UUID id, boolean active) {
        return new PostJpaEntity(
                id,
                "Main Post",
                "Building A",
                active,
                CREATED_AT,
                UPDATED_AT);
    }
}
