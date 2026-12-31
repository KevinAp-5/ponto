package com.glad.api.auth.internal.application.command;

import java.util.UUID;

import com.glad.api.auth.internal.domain.UserRole;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateUserAccountCommand(
        @NotBlank String username,
        @NotBlank String password,
        @NotNull UserRole role,
        UUID postId) {
}
