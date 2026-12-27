package com.glad.api.posts.internal.infrastructure.persistence;

import com.glad.api.posts.internal.domain.Post;

final class PostJpaMapper {

    private PostJpaMapper() {
    }

    static PostJpaEntity toEntity(Post post) {
        return new PostJpaEntity(
                post.getId(),
                post.getName(),
                post.getLocation(),
                post.isActive(),
                post.getCreatedAt(),
                post.getUpdatedAt());
    }

    static Post toDomain(PostJpaEntity entity) {
        return Post.restore(
                entity.getId(),
                entity.getName(),
                entity.getLocation(),
                entity.isActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }
}
