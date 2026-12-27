package com.glad.api.posts;

import java.util.UUID;

public record PostData(
    UUID id,
    String name,
    String location
) {

}
