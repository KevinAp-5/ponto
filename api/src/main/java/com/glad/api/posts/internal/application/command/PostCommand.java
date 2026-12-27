package com.glad.api.posts.internal.application.command;

import jakarta.validation.constraints.NotBlank;

public record PostCommand(

    @NotBlank String name,
    @NotBlank String location
) {

}
