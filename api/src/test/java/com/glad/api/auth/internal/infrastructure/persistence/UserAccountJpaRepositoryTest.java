package com.glad.api.auth.internal.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.transaction.TestTransaction;

import com.glad.api.auth.internal.domain.UserRole;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.LockModeType;
import jakarta.persistence.RollbackException;

@DataJpaTest
@EntityScan(basePackageClasses = UserAccountJpaEntity.class)
@EnableJpaRepositories(basePackageClasses = UserAccountJpaRepository.class)
@TestPropertySource(properties = {
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class UserAccountJpaRepositoryTest {

    @Autowired
    private UserAccountJpaRepository repository;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Test
    void saveInitializesVersion() {
        UserAccountJpaEntity entity = entity(UUID.randomUUID(), true, "hash", null);

        repository.saveAndFlush(entity);

        assertNotNull(entity.getVersion());
        assertEquals(0L, entity.getVersion());
    }

    @Test
    void findByIdPreservesVersion() {
        UUID id = UUID.randomUUID();
        repository.saveAndFlush(entity(id, true, "hash", null));
        TestTransaction.flagForCommit();
        TestTransaction.end();

        UserAccountJpaEntity persisted = repository.findById(id).orElseThrow();

        assertEquals(0L, persisted.getVersion());
    }

    @Test
    void updateIncrementsVersion() {
        UUID id = UUID.randomUUID();
        repository.saveAndFlush(entity(id, true, "hash", null));

        UserAccountJpaEntity loaded = repository.findById(id).orElseThrow();
        UserAccountJpaEntity updated = entity(
                id,
                loaded.isActive(),
                "new-hash",
                loaded.getVersion());
        UserAccountJpaEntity saved = repository.saveAndFlush(updated);

        assertEquals(1L, saved.getVersion());
    }

    @Test
    void staleOperationIsRejectedAndPersistedStateIsNotOverwritten() {
        UUID id = UUID.randomUUID();
        repository.saveAndFlush(entity(id, true, "hash", null));
        TestTransaction.flagForCommit();
        TestTransaction.end();

        EntityManager firstSession = entityManagerFactory.createEntityManager();
        EntityManager staleSession = entityManagerFactory.createEntityManager();
        firstSession.getTransaction().begin();
        staleSession.getTransaction().begin();

        UserAccountJpaEntity firstOperation =
                firstSession.find(UserAccountJpaEntity.class, id);
        UserAccountJpaEntity staleOperation =
                staleSession.find(UserAccountJpaEntity.class, id);
        assertEquals(firstOperation.getVersion(), staleOperation.getVersion());

        UserAccountJpaEntity passwordUpdate = entity(
                id,
                firstOperation.isActive(),
                "new-hash",
                firstOperation.getVersion());
        firstSession.merge(passwordUpdate);
        firstSession.getTransaction().commit();

        staleSession.lock(
                staleOperation,
                LockModeType.OPTIMISTIC_FORCE_INCREMENT);
        assertThrows(
                RollbackException.class,
                () -> staleSession.getTransaction().commit());

        firstSession.close();
        staleSession.close();

        EntityManager readSession = entityManagerFactory.createEntityManager();
        UserAccountJpaEntity persisted =
                readSession.find(UserAccountJpaEntity.class, id);
        assertTrue(persisted.isActive());
        assertEquals("new-hash", persisted.getPasswordHash());
        assertEquals(1L, persisted.getVersion());
        readSession.close();
    }

    private UserAccountJpaEntity entity(
            UUID id,
            boolean active,
            String passwordHash,
            Long version) {
        return new UserAccountJpaEntity(
                id,
                "inspector",
                UserRole.INSPETOR,
                UUID.randomUUID(),
                active,
                true,
                passwordHash,
                version);
    }
}
 