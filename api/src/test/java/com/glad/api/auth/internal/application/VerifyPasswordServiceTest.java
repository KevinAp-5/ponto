package com.glad.api.auth.internal.application;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.glad.api.auth.internal.domain.UserAccount;
import com.glad.api.auth.internal.domain.UserAccountRepository;
import com.glad.api.auth.internal.domain.UserAccount;
import com.glad.api.auth.internal.domain.UserRole;

@ExtendWith(MockitoExtension.class)
class VerifyPasswordServiceTest {

    @Mock
    private UserAccountRepository userAccountRepository;

    @Mock
    private PasswordHasher passwordHasher;

    @InjectMocks
    private VerifyPasswordService verifyPasswordService;

    @Test
    void verifyReturnsTrueForActiveAccountAndMatchingPassword() {
        UserAccount account = account(true);
        when(userAccountRepository.findByUsername("inspector")).thenReturn(Optional.of(account));
        when(passwordHasher.matches("secret", "hash")).thenReturn(true);

        assertTrue(verifyPasswordService.verify("  INSPECTOR  ", "secret"));
    }

    @Test
    void verifyReturnsFalseForWrongPassword() {
        UserAccount account = account(true);
        when(userAccountRepository.findByUsername("inspector")).thenReturn(Optional.of(account));
        when(passwordHasher.matches("wrong", "hash")).thenReturn(false);

        assertFalse(verifyPasswordService.verify("Inspector", "wrong"));
    }

    @Test
    void verifyReturnsFalseForInactiveAccount() {
        UserAccount account = account(false);
        when(userAccountRepository.findByUsername("inspector")).thenReturn(Optional.of(account));

        assertFalse(verifyPasswordService.verify("inspector", "secret"));
    }

    @Test
    void verifyReturnsFalseWhenAccountDoesNotExist() {
        when(userAccountRepository.findByUsername("missing")).thenReturn(Optional.empty());

        assertFalse(verifyPasswordService.verify("Missing", "secret"));
    }

    private UserAccount account(boolean active) {
        return UserAccount.restore(
                UUID.randomUUID(),
                "inspector",
                UserRole.INSPETOR,
                UUID.randomUUID(),
                active,
                false,
                "hash",
                0L);
    }
}
