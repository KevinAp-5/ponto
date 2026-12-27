package com.glad.api.posts.internal.web.dto;

import java.util.UUID;

public record PostResponse(
    UUID id,
    String name,
    String location
) {

}
