package com.glad.api.employees.internal.application.result;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateEmployeeResult(
     @NotBlank String name,
    @NotBlank String position,
    @NotNull UUID postId
) {

}
