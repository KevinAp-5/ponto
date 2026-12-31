package com.glad.api.auth.internal.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.test.context.TestPropertySource;

import com.glad.api.auth.internal.domain.UserAccount;
import com.glad.api.auth.internal.domain.UserRole;

@DataJpaTest
@EntityScan(basePackageClasses = UserAccountJpaEntity.class)
@EnableJpaRepositories(basePackageClasses = UserAccountJpaRepository.class)
@Import(UserAccountRepositoryAdapter.class)
@TestPropertySource(properties = {
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class UserAccountRepositoryAdapterJpaTest {

    @Autowired
    private UserAccountRepositoryAdapter adapter;

    @Autowired
    private UserAccountJpaRepository jpaRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void saveFlushesVersionAndReturnsPersistedVersion() {
        UserAccount account = UserAccount.create(
                "inspector",
                UserRole.INSPETOR,
                UUID.randomUUID(),
                "hash");

        UserAccount saved = adapter.save(account);

        assertNotNull(saved.getVersion());
        assertEquals(0L, saved.getVersion());
        assertEquals(0L, adapter.findById(saved.getId()).orElseThrow().getVersion());
    }

    @Test
    void saveFlushesUpdateAndReturnsIncrementedVersion() {
        UserAccount account = adapter.save(UserAccount.create(
                "inspector",
                UserRole.INSPETOR,
                UUID.randomUUID(),
                "hash"));
        account.changePassword("new-hash");

        UserAccount updated = adapter.save(account);

        assertEquals(1L, updated.getVersion());
        assertEquals(1L, adapter.findById(account.getId()).orElseThrow().getVersion());
    }

    @Test
    void staleAggregateSaveIsRejectedByOptimisticLock() {
        UUID postId = UUID.randomUUID();
        UserAccount current = adapter.save(UserAccount.create(
                "inspector",
                UserRole.INSPETOR,
                postId,
                "hash"));
        current.changePassword("new-hash");
        adapter.save(current);

        UserAccount stale = UserAccount.restore(
                current.getId(),
                "inspector",
                UserRole.INSPETOR,
                postId,
                true,
                true,
                "stale-hash",
                0L);

        assertThrows(
                ObjectOptimisticLockingFailureException.class,
                () -> adapter.save(stale));

        UserAccount persisted = adapter.findById(current.getId()).orElseThrow();
        assertEquals("new-hash", persisted.getPasswordHash());
        assertEquals(1L, persisted.getVersion());
    }

    @Test
    void duplicateUsernameConstraintIsTranslatedToUsernameConflict() {
        jdbcTemplate.execute(
                "ALTER TABLE user_account ADD CONSTRAINT "
                        + "uk_user_account_username UNIQUE(username)");
        UserAccount first = adapter.save(UserAccount.create(
                "inspector",
                UserRole.INSPETOR,
                UUID.randomUUID(),
                "hash"));
        assertNotNull(first.getVersion());

        UserAccount duplicate = UserAccount.create(
                "inspector",
                UserRole.INSPETOR,
                UUID.randomUUID(),
                "hash");

        assertThrows(
                com.glad.api.auth.internal.domain.UsernameConflictException.class,
                () -> adapter.save(duplicate));
    }
}
