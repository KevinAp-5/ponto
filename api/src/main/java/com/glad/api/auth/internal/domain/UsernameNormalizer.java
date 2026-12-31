package com.glad.api.auth.internal.domain;

import java.util.Locale;

public final class UsernameNormalizer {

    private UsernameNormalizer() {
    }

    public static String normalize(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be null or blank");
        }
        return username.trim().toLowerCase(Locale.ROOT);
    }
}
