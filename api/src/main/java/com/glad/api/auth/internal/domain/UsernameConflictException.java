package com.glad.api.auth.internal.domain;

public class UsernameConflictException extends RuntimeException {

    public UsernameConflictException(String username) {
        super("Username conflict: " + username);
    }
}
