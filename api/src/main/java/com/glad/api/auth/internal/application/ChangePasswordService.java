package com.glad.api.auth.internal.application;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.glad.api.auth.internal.application.command.ChangePasswordCommand;
import com.glad.api.auth.internal.application.exception.InvalidPasswordException;
import com.glad.api.auth.internal.application.exception.UserAccountNotFoundException;
import com.glad.api.auth.internal.domain.UserAccount;
import com.glad.api.auth.internal.domain.UserAccountRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ChangePasswordService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordHasher passwordHasher;

    @Transactional
    public void change(ChangePasswordCommand command) {
        UserAccount account = userAccountRepository.findById(command.userId())
                .orElseThrow(() -> new UserAccountNotFoundException(command.userId()));

        if (!passwordHasher.matches(command.currentPassword(), account.getPasswordHash())) {
            throw new InvalidPasswordException();
        }

        String newPasswordHash = passwordHasher.hash(command.newPassword());
        account.changePassword(newPasswordHash);
        userAccountRepository.save(account);
    }
}
