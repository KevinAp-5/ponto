package com.glad.api.auth.internal.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.glad.api.auth.internal.application.command.ChangePasswordCommand;
import com.glad.api.auth.internal.application.exception.InvalidPasswordException;
import com.glad.api.auth.internal.application.exception.UserAccountNotFoundException;
import com.glad.api.auth.internal.domain.UserAccount;
import com.glad.api.auth.internal.domain.UserAccountRepository;
import com.glad.api.auth.internal.domain.UserRole;

@ExtendWith(MockitoExtension.class)
class ChangePasswordServiceTest {

    @Mock
    private UserAccountRepository userAccountRepository;

    @Mock
    private PasswordHasher passwordHasher;

    @InjectMocks
    private ChangePasswordService changePasswordService;

    @Test
    void changeVerifiesCurrentPasswordHashesNewPasswordAndSaves() {
        UUID userId = UUID.randomUUID();
        UserAccount account = account(userId);
        ChangePasswordCommand command = new ChangePasswordCommand(
                userId,
                "current",
                "new");

        when(userAccountRepository.findById(userId)).thenReturn(Optional.of(account));
        when(passwordHasher.matches("current", "old-hash")).thenReturn(true);
        when(passwordHasher.hash("new")).thenReturn("new-hash");

        changePasswordService.change(command);

        assertEquals("new-hash", account.getPasswordHash());
        assertFalse(account.isRequiresPasswordChange());
        verify(userAccountRepository).save(account);
    }

    @Test
    void changeRejectsInvalidCurrentPassword() {
        UUID userId = UUID.randomUUID();
        UserAccount account = account(userId);
        ChangePasswordCommand command = new ChangePasswordCommand(
                userId,
                "wrong",
                "new");

        when(userAccountRepository.findById(userId)).thenReturn(Optional.of(account));
        when(passwordHasher.matches("wrong", "old-hash")).thenReturn(false);

        assertThrows(InvalidPasswordException.class, () -> changePasswordService.change(command));
        verify(passwordHasher, never()).hash(any());
        verify(userAccountRepository, never()).save(any(UserAccount.class));
    }

    @Test
    void changeThrowsWhenAccountDoesNotExist() {
        UUID userId = UUID.randomUUID();
        ChangePasswordCommand command = new ChangePasswordCommand(
                userId,
                "current",
                "new");

        when(userAccountRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(
                UserAccountNotFoundException.class,
                () -> changePasswordService.change(command));
        verify(passwordHasher, never()).matches(any(), any());
        verify(userAccountRepository, never()).save(any(UserAccount.class));
    }

    @Test
    void changePropagatesPersistenceFailure() {
        UUID userId = UUID.randomUUID();
        UserAccount account = account(userId);
        ChangePasswordCommand command = new ChangePasswordCommand(
                userId,
                "current",
                "new");
        RuntimeException failure = new RuntimeException("database unavailable");

        when(userAccountRepository.findById(userId)).thenReturn(Optional.of(account));
        when(passwordHasher.matches("current", "old-hash")).thenReturn(true);
        when(passwordHasher.hash("new")).thenReturn("new-hash");
        doThrow(failure).when(userAccountRepository).save(account);

        RuntimeException thrown = assertThrows(
                RuntimeException.class,
                () -> changePasswordService.change(command));

        assertEquals(failure, thrown);
    }

    private UserAccount account(UUID id) {
        return UserAccount.restore(
                id,
                "inspector",
                UserRole.INSPETOR,
                UUID.randomUUID(),
                true,
                true,
                "old-hash",
                0L);
    }
}
