package com.glad.api.posts.internal.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PostRepository {

    Optional<Post> findById(UUID id);

    Post save(Post post);

    Optional<Post> findByName(String name);

    List<Post> findAllByActiveTrue();

    boolean existsById(UUID id);
}
