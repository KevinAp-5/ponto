package com.glad.api.auth.internal.application;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.glad.api.auth.internal.application.command.CreateUserAccountCommand;
import com.glad.api.auth.internal.application.exception.UsernameAlreadyExistsException;
import com.glad.api.auth.internal.application.result.CreateUserAccountResult;
import com.glad.api.auth.internal.domain.UserAccount;
import com.glad.api.auth.internal.domain.UserAccountRepository;
import com.glad.api.auth.internal.domain.UsernameNormalizer;
import com.glad.api.auth.internal.domain.UsernameConflictException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CreateUserAccountService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordHasher passwordHasher;

    @Transactional
    public CreateUserAccountResult create(CreateUserAccountCommand command) {
        String normalizedUsername = UsernameNormalizer.normalize(command.username());

        if (userAccountRepository.existsByUsername(normalizedUsername)) {
            throw new UsernameAlreadyExistsException(normalizedUsername);
        }

        String passwordHash = passwordHasher.hash(command.password());
        UserAccount userAccount = UserAccount.create(
                normalizedUsername,
                command.role(),
                command.postId(),
                passwordHash);

        UserAccount saved;
        try {
            saved = userAccountRepository.save(userAccount);
        } catch (UsernameConflictException exception) {
            throw new UsernameAlreadyExistsException(normalizedUsername);
        }
        return new CreateUserAccountResult(
                saved.getId(),
                saved.getUsername(),
                saved.getRole(),
                saved.getPostId());
    }
}
