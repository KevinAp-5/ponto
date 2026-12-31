package com.glad.api.auth.internal.domain;

import java.util.UUID;
import java.util.Locale;

public class UserAccount {

    private final UUID id;
    private final String username;
    private UserRole role;
    private UUID postId;
    private boolean active;
    private boolean requiresPasswordChange;
    private String passwordHash;

    private UserAccount(UUID id, String username, UserRole role, UUID postId, boolean active,
            boolean requiresPasswordChange, String passwordHash) {

        if (id == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be null or blank");
        }
        if (role == null) {
            throw new IllegalArgumentException("User role cannot be null");
        }
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("Password hash cannot be null or blank");
        }
        if (!UserRole.ADMIN.equals(role) && postId == null) {
            throw new IllegalArgumentException("Post ID cannot be null for non-admin users");
        }
        this.id = id;
        this.username = normalizeUsername(username);
        this.role = role;
        this.postId = postId;
        this.active = active;
        this.requiresPasswordChange = requiresPasswordChange;
        this.passwordHash = passwordHash;
    }

    public static UserAccount create(String username, UserRole role, UUID postId, String passwordHash) {
        UUID id = UUID.randomUUID();
        boolean changePassword = true;
        return new UserAccount(id, username, role, postId, true, changePassword, passwordHash);
    }

    public static UserAccount restore(UUID id, String username, UserRole role, UUID postId, boolean active,
            boolean requiresPasswordChange, String passwordHash) {
        return new UserAccount(id, username, role, postId, active, requiresPasswordChange, passwordHash);
    }

    public static String normalizeUsername(String username) {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be null or blank");
        }
        return username.trim().toLowerCase(Locale.ROOT);
    }

    public void changePassword(String passwordHash) {
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("Password hash cannot be blank");
        }
        this.passwordHash = passwordHash;
        this.requiresPasswordChange = false;
    }

    public void deactivate() {
        this.active = false;
    }

    public void activate() {
        this.active = true;
    }

    public UUID getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public UserRole getRole() {
        return role;
    }

    public UUID getPostId() {
        return postId;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isRequiresPasswordChange() {
        return requiresPasswordChange;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
}
