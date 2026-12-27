package com.glad.api.posts.internal.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.glad.api.posts.internal.domain.Post;
import com.glad.api.posts.internal.domain.PostRepository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class PostRepositoryAdapter implements PostRepository{
    private final PostJpaRepository jpaRepository;

    @Override
    public Optional<Post> findById(UUID id) {
        return jpaRepository.findById(id).map(PostJpaMapper::toDomain);
    }

    @Override
    public Post save(Post post) {
        PostJpaEntity entity = jpaRepository.save(PostJpaMapper.toEntity(post));
        return PostJpaMapper.toDomain(entity);
    }

    @Override
    public Optional<Post> findByName(String name) {
        return jpaRepository.findByName(name).map(PostJpaMapper::toDomain);
    }

    @Override
    public List<Post> findAllByActiveTrue() {
        return jpaRepository.findAllByActiveTrue()
            .stream()
            .map(PostJpaMapper::toDomain)
            .toList();

    }

    @Override
    public boolean existsById(UUID id) {
        return jpaRepository.existsById(id);
    }

}
