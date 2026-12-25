package com.glad.api.posts.internal.domain;

import java.util.UUID;

import org.springframework.stereotype.Repository;

@Repository
public interface PostRepository {

    Post findById(UUID id);

    Post save(Post post);

    Post findByName(String name);

    Post update(Post post);

    Post findAllByActiveTrue();
}
