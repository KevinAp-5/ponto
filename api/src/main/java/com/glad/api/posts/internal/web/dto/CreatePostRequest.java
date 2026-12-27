package com.glad.api.posts.internal.web.dto;

import jakarta.validation.constraints.NotBlank;

public record CreatePostRequest(
    @NotBlank(message = "Name is required") String name,
    @NotBlank(message = "Location is required") String location
) {

}
