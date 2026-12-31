package com.glad.api.auth.internal.infrastructure.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BCryptPasswordHasherTest {

    private final BCryptPasswordHasher passwordHasher = new BCryptPasswordHasher();

    @Test
    void hashCreatesBcryptHashThatMatchesRawPassword() {
        String hash = passwordHasher.hash("secret");

        assertNotEquals("secret", hash);
        assertTrue(passwordHasher.matches("secret", hash));
    }

    @Test
    void matchesRejectsDifferentPassword() {
        String hash = passwordHasher.hash("secret");

        assertFalse(passwordHasher.matches("other", hash));
    }
}
