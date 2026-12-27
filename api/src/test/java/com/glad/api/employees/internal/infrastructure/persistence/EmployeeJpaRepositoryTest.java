package com.glad.api.employees.internal.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import jakarta.persistence.EntityManager;

@DataJpaTest
class EmployeeJpaRepositoryTest {

    private static final Instant CREATED_AT = Instant.parse("2026-12-25T10:00:00Z");
    private static final Instant UPDATED_AT = Instant.parse("2026-12-25T11:00:00Z");

    @Autowired
    private EmployeeJpaRepository repository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void saveAndFindByIdPersistsAllFields() {
        EmployeeJpaEntity entity = entity(UUID.randomUUID(), postId(), "123", true);

        repository.saveAndFlush(entity);
        EmployeeJpaEntity persisted = repository.findById(entity.getId()).orElseThrow();

        assertEntity(entity, persisted);
    }

    @Test
    void findByRegistrationNumberReturnsMatchingEntity() {
        EmployeeJpaEntity entity = entity(UUID.randomUUID(), postId(), "123", true);
        repository.saveAndFlush(entity);

        EmployeeJpaEntity persisted = repository.findByRegistrationNumber("123").orElseThrow();

        assertEntity(entity, persisted);
    }

    @Test
    void findByRegistrationNumberReturnsEmptyWhenNotFound() {
        assertTrue(repository.findByRegistrationNumber("missing").isEmpty());
    }

    @Test
    void findAllByPostIdReturnsOnlyEntitiesFromPost() {
        UUID postId = postId();
        UUID otherPostId = postId();
        repository.saveAllAndFlush(List.of(
                entity(UUID.randomUUID(), postId, "123", true),
                entity(UUID.randomUUID(), postId, "456", false),
                entity(UUID.randomUUID(), otherPostId, "789", true)));

        List<EmployeeJpaEntity> result = repository.findAllByPostId(postId);

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(value -> value.getPostId().equals(postId)));
    }

    @Test
    void findAllByActiveTrueReturnsOnlyActiveEntities() {
        repository.saveAllAndFlush(List.of(
                entity(UUID.randomUUID(), postId(), "123", true),
                entity(UUID.randomUUID(), postId(), "456", false)));

        List<EmployeeJpaEntity> result = repository.findAllByActiveTrue();

        assertEquals(1, result.size());
        assertTrue(result.get(0).isActive());
    }

    @Test
    void findAllByPostIdAndActiveTrueAppliesBothFilters() {
        UUID postId = postId();
        repository.saveAllAndFlush(List.of(
                entity(UUID.randomUUID(), postId, "123", true),
                entity(UUID.randomUUID(), postId, "456", false),
                entity(UUID.randomUUID(), postId(), "789", true)));

        List<EmployeeJpaEntity> result = repository.findAllByPostIdAndActiveTrue(postId);

        assertEquals(1, result.size());
        assertEquals(postId, result.get(0).getPostId());
        assertTrue(result.get(0).isActive());
    }

    @Test
    void existsByRegistrationNumberReturnsTrueAndFalse() {
        repository.saveAndFlush(entity(UUID.randomUUID(), postId(), "123", true));

        assertTrue(repository.existsByRegistrationNumber("123"));
        assertFalse(repository.existsByRegistrationNumber("456"));
    }

    @Test
    void saveAndFlushRejectsDuplicateRegistrationNumber() {
        UUID postId = postId();
        repository.saveAndFlush(entity(UUID.randomUUID(), postId, "123", true));

        assertThrows(
                DataIntegrityViolationException.class,
                () -> repository.saveAndFlush(
                        entity(UUID.randomUUID(), postId, "123", false)));
    }

    @Test
    void saveUpdatesExistingEntity() {
        UUID employeeId = UUID.randomUUID();
        UUID oldPostId = postId();
        UUID newPostId = postId();
        repository.saveAndFlush(entity(employeeId, oldPostId, "123", true));

        EmployeeJpaEntity updated = new EmployeeJpaEntity(
                employeeId,
                "Ana Silva",
                "123",
                "Lead Developer",
                newPostId,
                false,
                CREATED_AT,
                UPDATED_AT);
        repository.saveAndFlush(updated);

        EmployeeJpaEntity persisted = repository.findById(employeeId).orElseThrow();
        assertEquals("Ana Silva", persisted.getName());
        assertEquals("Lead Developer", persisted.getPosition());
        assertFalse(persisted.isActive());
        assertEquals(updated.getPostId(), persisted.getPostId());
    }

    private EmployeeJpaEntity entity(
            UUID employeeId,
            UUID postId,
            String registrationNumber,
            boolean active) {

        return new EmployeeJpaEntity(
                employeeId,
                "Ana",
                registrationNumber,
                "Developer",
                postId,
                active,
                CREATED_AT,
                UPDATED_AT);
    }

    private UUID postId() {
        UUID postId = UUID.randomUUID();
        entityManager.createNativeQuery(
                        """
                        INSERT INTO posts (
                            id,
                            name,
                            location,
                            active,
                            created_at,
                            updated_at
                        ) VALUES (
                            :id,
                            :name,
                            :location,
                            TRUE,
                            CURRENT_TIMESTAMP,
                            CURRENT_TIMESTAMP
                        )
                        """)
                .setParameter("id", postId)
                .setParameter("name", "Post")
                .setParameter("location", "Location")
                .executeUpdate();
        return postId;
    }

    private void assertEntity(EmployeeJpaEntity expected, EmployeeJpaEntity actual) {
        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getName(), actual.getName());
        assertEquals(expected.getRegistrationNumber(), actual.getRegistrationNumber());
        assertEquals(expected.getPosition(), actual.getPosition());
        assertEquals(expected.getPostId(), actual.getPostId());
        assertEquals(expected.isActive(), actual.isActive());
        assertEquals(expected.getCreatedAt(), actual.getCreatedAt());
        assertEquals(expected.getUpdatedAt(), actual.getUpdatedAt());
    }
}
