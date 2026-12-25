package com.glad.api.employees.internal.web.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateEmployeeRequest(

    @NotBlank String name,
    @NotBlank String registrationNumber,
    @NotBlank String position,
    @NotNull UUID postId
) {

}
