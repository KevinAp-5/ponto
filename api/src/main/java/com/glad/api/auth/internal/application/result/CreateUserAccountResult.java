package com.glad.api.auth.internal.application.result;

import java.util.UUID;

import com.glad.api.auth.internal.domain.UserRole;

public record CreateUserAccountResult(
        UUID id,
        String username,
        UserRole role,
        UUID postId) {
}
