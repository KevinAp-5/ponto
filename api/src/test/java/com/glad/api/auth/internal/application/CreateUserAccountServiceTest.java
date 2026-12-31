package com.glad.api.auth.internal.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.glad.api.auth.internal.application.command.CreateUserAccountCommand;
import com.glad.api.auth.internal.application.exception.UsernameAlreadyExistsException;
import com.glad.api.auth.internal.application.result.CreateUserAccountResult;
import com.glad.api.auth.internal.domain.UserAccount;
import com.glad.api.auth.internal.domain.UserAccountRepository;
import com.glad.api.auth.internal.domain.UserRole;
import com.glad.api.auth.internal.domain.UsernameConflictException;

@ExtendWith(MockitoExtension.class)
class CreateUserAccountServiceTest {

    @Mock
    private UserAccountRepository userAccountRepository;

    @Mock
    private PasswordHasher passwordHasher;

    @InjectMocks
    private CreateUserAccountService createUserAccountService;

    @Test
    void createNormalizesUsernameHashesPasswordAndSavesAccount() {
        UUID postId = UUID.randomUUID();
        CreateUserAccountCommand command = new CreateUserAccountCommand(
                "  Inspector  ",
                "secret",
                UserRole.INSPETOR,
                postId);

        when(userAccountRepository.existsByUsername("inspector")).thenReturn(false);
        when(passwordHasher.hash("secret")).thenReturn("hashed-secret");
        when(userAccountRepository.save(any(UserAccount.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CreateUserAccountResult result = createUserAccountService.create(command);

        ArgumentCaptor<UserAccount> captor = ArgumentCaptor.forClass(UserAccount.class);
        verify(userAccountRepository).save(captor.capture());
        UserAccount saved = captor.getValue();

        assertEquals("inspector", saved.getUsername());
        assertEquals("hashed-secret", saved.getPasswordHash());
        assertEquals(postId, saved.getPostId());
        assertEquals(result.id(), saved.getId());
        assertEquals(result.username(), saved.getUsername());
    }

    @Test
    void createThrowsWhenUsernameAlreadyExists() {
        CreateUserAccountCommand command = new CreateUserAccountCommand(
                "Inspector",
                "secret",
                UserRole.INSPETOR,
                UUID.randomUUID());

        when(userAccountRepository.existsByUsername("inspector")).thenReturn(true);

        assertThrows(
                UsernameAlreadyExistsException.class,
                () -> createUserAccountService.create(command));
        verify(passwordHasher, never()).hash(any());
        verify(userAccountRepository, never()).save(any(UserAccount.class));
    }

    @Test
    void createTranslatesConcurrentUsernameConflict() {
        CreateUserAccountCommand command = new CreateUserAccountCommand(
                "Inspector",
                "secret",
                UserRole.INSPETOR,
                UUID.randomUUID());

        when(userAccountRepository.existsByUsername("inspector")).thenReturn(false);
        when(passwordHasher.hash("secret")).thenReturn("hashed-secret");
        when(userAccountRepository.save(any(UserAccount.class)))
                .thenThrow(new UsernameConflictException("inspector"));

        assertThrows(
                UsernameAlreadyExistsException.class,
                () -> createUserAccountService.create(command));
    }
}
