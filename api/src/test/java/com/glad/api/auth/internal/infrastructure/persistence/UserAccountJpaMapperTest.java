package com.glad.api.auth.internal.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.glad.api.auth.internal.domain.UserAccount;
import com.glad.api.auth.internal.domain.UserRole;

class UserAccountJpaMapperTest {

    @Test
    void toEntityPreservesAllAggregateFields() {
        UUID id = UUID.randomUUID();
        UUID postId = UUID.randomUUID();
        UserAccount account = UserAccount.restore(
                id,
                "inspector",
                UserRole.INSPETOR,
                postId,
                false,
                true,
                "hash",
                7L);

        UserAccountJpaEntity entity = UserAccountJpaMapper.toEntity(account);

        assertEquals(id, entity.getId());
        assertEquals("inspector", entity.getUsername());
        assertEquals(UserRole.INSPETOR, entity.getRole());
        assertEquals(postId, entity.getPostId());
        assertFalse(entity.isActive());
        assertTrue(entity.isRequiresPasswordChange());
        assertEquals("hash", entity.getPasswordHash());
        assertEquals(7L, entity.getVersion());
    }

    @Test
    void toDomainUsesRestoreAndPreservesAllEntityFields() {
        UUID id = UUID.randomUUID();
        UserAccountJpaEntity entity = new UserAccountJpaEntity(
                id,
                "admin",
                UserRole.ADMIN,
                null,
                true,
                false,
                "hash",
                7L);

        UserAccount account = UserAccountJpaMapper.toDomain(entity);

        assertEquals(id, account.getId());
        assertEquals("admin", account.getUsername());
        assertEquals(UserRole.ADMIN, account.getRole());
        assertNull(account.getPostId());
        assertTrue(account.isActive());
        assertFalse(account.isRequiresPasswordChange());
        assertEquals("hash", account.getPasswordHash());
        assertEquals(7L, account.getVersion());
    }
}
