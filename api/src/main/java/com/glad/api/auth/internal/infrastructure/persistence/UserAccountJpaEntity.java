package com.glad.api.auth.internal.infrastructure.persistence;

import java.util.UUID;

import com.glad.api.auth.internal.domain.UserRole;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "user_account")
public class UserAccountJpaEntity {

    @Id
    @Column(name = "id", columnDefinition = "uuid", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "username", nullable = false, length = 100)
    private String username;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private UserRole role;

    @Column(name = "post_id")
    private UUID postId;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Column(name = "requires_password_change", nullable = false)
    private boolean requiresPasswordChange;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    protected UserAccountJpaEntity() {
    }

    public UserAccountJpaEntity(
            UUID id,
            String username,
            UserRole role,
            UUID postId,
            boolean active,
            boolean requiresPasswordChange,
            String passwordHash,
            Long version) {

        this.id = id;
        this.username = username;
        this.role = role;
        this.postId = postId;
        this.active = active;
        this.requiresPasswordChange = requiresPasswordChange;
        this.passwordHash = passwordHash;
        this.version = version;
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