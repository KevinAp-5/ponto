package com.glad.api.posts.internal.infrastructure;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.glad.api.posts.PostLookup;
import com.glad.api.posts.internal.domain.Post;

@Repository
public interface PostRepository extends JpaRepository<Post, UUID>, PostLookup {
}
