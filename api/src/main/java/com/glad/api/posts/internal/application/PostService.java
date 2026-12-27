package com.glad.api.posts.internal.application;

import java.util.List;
import java.util.UUID;

import com.glad.api.posts.internal.application.command.PostCommand;
import com.glad.api.posts.internal.application.result.PostResult;

public interface PostService {
    
    PostResult create(PostCommand post);

    PostResult findById(UUID id);

    PostResult findByName(String name);

    boolean deactivate(UUID id);

    List<PostResult> findAllByActiveTrue();
}
