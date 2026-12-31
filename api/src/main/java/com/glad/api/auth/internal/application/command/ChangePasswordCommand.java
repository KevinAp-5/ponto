package com.glad.api.auth.internal.application.command;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ChangePasswordCommand(
        @NotNull UUID userId,
        @NotBlank String currentPassword,
        @NotBlank String newPassword) {
}
