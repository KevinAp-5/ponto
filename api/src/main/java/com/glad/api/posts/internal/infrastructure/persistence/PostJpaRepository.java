package com.glad.api.posts.internal.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PostJpaRepository extends JpaRepository<PostJpaEntity, UUID> {

    Optional<PostJpaEntity> findByName(String name);
    Optional<PostJpaEntity> findByIdAndActiveTrue(UUID id);
    List<PostJpaEntity> findAllByActiveTrue();
}
