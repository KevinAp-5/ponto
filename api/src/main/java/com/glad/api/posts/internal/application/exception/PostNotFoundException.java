package com.glad.api.posts.internal.application.exception;

import java.util.UUID;

public class PostNotFoundException extends RuntimeException{
    public PostNotFoundException(UUID id) {
        super("Post not found: " + id);
    }

    public PostNotFoundException(String name) {
        super("Post not found: " + name);
    }
}
