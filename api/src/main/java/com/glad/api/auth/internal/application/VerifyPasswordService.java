package com.glad.api.auth.internal.application;

import org.springframework.stereotype.Service;

import com.glad.api.auth.internal.domain.UserAccountRepository;
import com.glad.api.auth.internal.domain.UsernameNormalizer;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VerifyPasswordService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordHasher passwordHasher;

    public boolean verify(String username, String rawPassword) {
        String normalizedUsername = UsernameNormalizer.normalize(username);
        return userAccountRepository.findByUsername(normalizedUsername)
                .filter(account -> account != null && account.isActive())
                .map(account -> passwordHasher.matches(rawPassword, account.getPasswordHash()))
                .orElse(false);
    }
}
