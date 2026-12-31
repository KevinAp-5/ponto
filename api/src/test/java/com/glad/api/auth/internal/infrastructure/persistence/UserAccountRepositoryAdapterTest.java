package com.glad.api.auth.internal.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.dao.DataIntegrityViolationException;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.glad.api.auth.internal.domain.UserAccount;
import com.glad.api.auth.internal.domain.UserRole;
import com.glad.api.auth.internal.domain.UsernameConflictException;

@ExtendWith(MockitoExtension.class)
class UserAccountRepositoryAdapterTest {

    @Mock
    private UserAccountJpaRepository jpaRepository;

    @InjectMocks
    private UserAccountRepositoryAdapter adapter;

    @Test
    void saveMapsAggregateToJpaEntityAndReturnsDomain() {
        UserAccount account = account(UUID.randomUUID(), true);
        when(jpaRepository.saveAndFlush(any(UserAccountJpaEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        UserAccount saved = adapter.save(account);

        ArgumentCaptor<UserAccountJpaEntity> captor =
                ArgumentCaptor.forClass(UserAccountJpaEntity.class);
        verify(jpaRepository).saveAndFlush(captor.capture());
        assertEntity(account, captor.getValue());
        assertAccount(account, saved);
    }

    @Test
    void savePropagatesJpaFailure() {
        RuntimeException failure = new RuntimeException("database unavailable");
        when(jpaRepository.saveAndFlush(any(UserAccountJpaEntity.class))).thenThrow(failure);

        RuntimeException thrown = assertThrows(
                RuntimeException.class,
                () -> adapter.save(account(UUID.randomUUID(), true)));

        assertSame(failure, thrown);
    }

    @Test
    void saveTranslatesUsernameConstraintViolation() {
        DataIntegrityViolationException failure = new DataIntegrityViolationException(
                "constraint uk_user_account_username violated");
        when(jpaRepository.saveAndFlush(any(UserAccountJpaEntity.class))).thenThrow(failure);

        assertThrows(
                UsernameConflictException.class,
                () -> adapter.save(account(UUID.randomUUID(), true)));
    }

    @Test
    void savePropagatesOtherIntegrityViolation() {
        DataIntegrityViolationException failure = new DataIntegrityViolationException(
                "constraint fk_user_account_post violated");
        when(jpaRepository.saveAndFlush(any(UserAccountJpaEntity.class))).thenThrow(failure);

        DataIntegrityViolationException thrown = assertThrows(
                DataIntegrityViolationException.class,
                () -> adapter.save(account(UUID.randomUUID(), true)));

        assertSame(failure, thrown);
    }

    @Test
    void findByIdMapsJpaEntityToDomain() {
        UUID id = UUID.randomUUID();
        when(jpaRepository.findById(id))
                .thenReturn(Optional.of(jpaEntity(id, UUID.randomUUID(), true)));

        UserAccount result = adapter.findById(id).orElseThrow();

        assertEquals(id, result.getId());
        assertEquals("inspector", result.getUsername());
    }

    @Test
    void findByIdReturnsEmptyWhenJpaRepositoryReturnsEmpty() {
        UUID id = UUID.randomUUID();
        when(jpaRepository.findById(id)).thenReturn(Optional.empty());

        assertTrue(adapter.findById(id).isEmpty());
    }

    @Test
    void findByUsernameNormalizesAndMapsJpaEntityToDomain() {
        UUID id = UUID.randomUUID();
        when(jpaRepository.findByUsernameIgnoreCase("inspector"))
                .thenReturn(Optional.of(jpaEntity(id, UUID.randomUUID(), true)));

        UserAccount result = adapter.findByUsername("  INSPECTOR  ").orElseThrow();

        assertEquals(id, result.getId());
        assertEquals("inspector", result.getUsername());
    }

    @Test
    void findByUsernameReturnsEmptyWhenJpaRepositoryReturnsEmpty() {
        when(jpaRepository.findByUsernameIgnoreCase("inspector"))
                .thenReturn(Optional.empty());

        assertTrue(adapter.findByUsername("Inspector").isEmpty());
    }

    @Test
    void existsByUsernameNormalizesAndReturnsTrue() {
        when(jpaRepository.existsByUsernameIgnoreCase("inspector")).thenReturn(true);

        assertTrue(adapter.existsByUsername("  INSPECTOR  "));
    }

    @Test
    void existsByUsernameReturnsFalse() {
        when(jpaRepository.existsByUsernameIgnoreCase("missing")).thenReturn(false);

        assertFalse(adapter.existsByUsername("Missing"));
    }

    private UserAccount account(UUID postId, boolean active) {
        return UserAccount.restore(
                UUID.randomUUID(),
                "inspector",
                UserRole.INSPETOR,
                postId,
                active,
                true,
                "hash",
                0L);
    }

    private UserAccountJpaEntity jpaEntity(UUID id, UUID postId, boolean active) {
        return new UserAccountJpaEntity(
                id,
                "inspector",
                UserRole.INSPETOR,
                postId,
                active,
                true,
                "hash",
                0L);
    }

    private void assertEntity(UserAccount account, UserAccountJpaEntity entity) {
        assertEquals(account.getId(), entity.getId());
        assertEquals(account.getUsername(), entity.getUsername());
        assertEquals(account.getRole(), entity.getRole());
        assertEquals(account.getPostId(), entity.getPostId());
        assertEquals(account.isActive(), entity.isActive());
        assertEquals(account.isRequiresPasswordChange(), entity.isRequiresPasswordChange());
        assertEquals(account.getPasswordHash(), entity.getPasswordHash());
        assertEquals(account.getVersion(), entity.getVersion());
    }

    private void assertAccount(UserAccount expected, UserAccount actual) {
        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getUsername(), actual.getUsername());
        assertEquals(expected.getRole(), actual.getRole());
        assertEquals(expected.getPostId(), actual.getPostId());
        assertEquals(expected.isActive(), actual.isActive());
        assertEquals(expected.isRequiresPasswordChange(), actual.isRequiresPasswordChange());
        assertEquals(expected.getPasswordHash(), actual.getPasswordHash());
        assertEquals(expected.getVersion(), actual.getVersion());
    }
}
