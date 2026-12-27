package com.glad.api.employees.internal.application.exception;

import java.util.UUID;

public class EmployeePostNotFoundException extends RuntimeException {

    public EmployeePostNotFoundException(UUID postId) {
        super("Post not found: " + postId);
    }

}
