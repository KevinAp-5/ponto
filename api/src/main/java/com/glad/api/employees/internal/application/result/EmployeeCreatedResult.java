package com.glad.api.employees.internal.application.result;

import java.util.UUID;

import jakarta.validation.constraints.NotNull;

public record EmployeeCreatedResult(
    @NotNull UUID id
) {

}
