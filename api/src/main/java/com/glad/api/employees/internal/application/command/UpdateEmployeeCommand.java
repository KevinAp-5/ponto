package com.glad.api.employees.internal.application.command;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateEmployeeCommand(
     @NotBlank String name,
    @NotBlank String position,
    @NotNull UUID postId
) {

}
