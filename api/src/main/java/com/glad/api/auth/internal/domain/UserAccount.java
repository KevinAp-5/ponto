package com.glad.api.auth.internal.domain;

import java.util.UUID;

public class UserAccount {

    private final UUID id;
    private final String username;
    private UserRole role;
    private UUID postId;
    private boolean active;
    private boolean requiresPasswordChange;
    private String passwordHash;
    private final Long version;

    private UserAccount(UUID id, String username, UserRole role, UUID postId, boolean active,
            boolean requiresPasswordChange, String passwordHash, Long version) {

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
        this.username = username;
        this.role = role;
        this.postId = postId;
        this.active = active;
        this.requiresPasswordChange = requiresPasswordChange;
        this.passwordHash = passwordHash;
        this.version = version;
    }

    public static UserAccount create(String username, UserRole role, UUID postId, String passwordHash) {
        UUID id = UUID.randomUUID();
        boolean changePassword = true;
        return new UserAccount(id, username, role, postId, true, changePassword, passwordHash, null);
    }

    public static UserAccount restore(UUID id, String username, UserRole role, UUID postId, boolean active,
            boolean requiresPasswordChange, String passwordHash, Long version) {
        return new UserAccount(id, username, role, postId, active, requiresPasswordChange, passwordHash, version);
    }

    public void changePassword(String passwordHash) {
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("Password hash cannot be blank");
        }
        this.passwordHash = passwordHash;
        this.requiresPasswordChange = false;
    }

    public void changeRole(UserRole newRole) {
        if (newRole == null) {
            throw new IllegalArgumentException("User role cannot be null");
        }
        if (!UserRole.ADMIN.equals(newRole) && this.postId == null) {
            throw new IllegalArgumentException("Post ID cannot be null for non-admin users");
        }
        this.role = newRole;
    }

    public void changePost(UUID newPostId) {
        if (!UserRole.ADMIN.equals(this.role) && newPostId == null) {
            throw new IllegalArgumentException("Post ID cannot be null for non-admin users");
        }
        this.postId = newPostId;
    }

    public void changePostId(UUID postId) {
        changePost(postId);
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

    public Long getVersion() {
        return version;
    }
}
