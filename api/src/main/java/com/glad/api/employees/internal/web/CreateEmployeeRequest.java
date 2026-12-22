package com.glad.api.employees.internal.web;

import com.glad.api.posts.internal.domain.Post;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateEmployeeRequest(

    @NotBlank String name,
    @NotBlank String registrationNumber,
    @NotBlank String position,
    @NotNull Post post
) {

}
