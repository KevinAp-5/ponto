package com.glad.api.posts.internal.application.result;

import java.util.UUID;

public record PostResult(
    UUID id,
    String name,
    String location
) {

}
