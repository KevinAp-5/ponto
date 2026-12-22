package com.glad.api.employees.internal.domain;

import java.time.LocalDateTime;
import java.util.UUID;

import com.glad.api.posts.internal.domain.Post;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "employees")
@Getter

public class Employee {

    protected Employee() {}

    public Employee (String name, String registrationNumber, String position, Post post) {
        this.name = name;
        this.registrationNumber = registrationNumber;
        this.position = position;
        this.post = post;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", columnDefinition = "uuid", updatable = false, nullable = false)
    @Setter(AccessLevel.NONE)
    private UUID id;

    @Column(name = "name", nullable = false, updatable = true)
    private String name;

    @Column(name = "registration_number", nullable = false, updatable = false, unique = true)
    @Setter(AccessLevel.NONE)
    private String registrationNumber;

    @Column(name = "position", nullable = true, updatable = true)
    private String position;

    @Column(nullable = false, updatable = true)
    private boolean active = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id", nullable = false)
    private Post post;

    @Column(name = "created_at", nullable = false)
    @Setter(AccessLevel.NONE)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    @Setter(AccessLevel.NONE)
    private LocalDateTime updatedAt;

    @PrePersist
    void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public void changePost(Post post) {
        this.post = post;
    }
}
