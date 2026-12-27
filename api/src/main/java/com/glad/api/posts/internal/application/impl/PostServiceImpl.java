package com.glad.api.posts.internal.application.impl;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.glad.api.posts.internal.application.PostService;
import com.glad.api.posts.internal.application.command.PostCommand;
import com.glad.api.posts.internal.application.exception.PostNotFoundException;
import com.glad.api.posts.internal.application.result.PostResult;
import com.glad.api.posts.internal.domain.Post;
import com.glad.api.posts.internal.domain.PostRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;

    @Override
    @Transactional
    public PostResult create(PostCommand postCommand) {
        Post post = postRepository.save(Post.create(postCommand.name(), postCommand.location()));
        return new PostResult(post.getId(), post.getName(), post.getLocation());
    }

    @Override
    public PostResult findById(UUID id) {
        Post post = postRepository.findById(id)
        .orElseThrow(() -> new PostNotFoundException(id));
        return new PostResult(post.getId(), post.getName(), post.getLocation());
    }

    @Override
    public PostResult findByName(String name) {
        Post post = postRepository.findByName(name)
            .orElseThrow(() -> new PostNotFoundException(name));

        return new PostResult(post.getId(), post.getName(), post.getLocation());
    }

    @Override
    @Transactional
    public boolean deactivate(UUID id) {
        Post post = postRepository.findById(id)
            .orElseThrow(() -> new PostNotFoundException(id));
        if (!post.isActive()) {
            return false;
        }
        post.deactivate(Instant.now());
        postRepository.save(post);
        return true;
    }

    @Override
    public List<PostResult> findAllByActiveTrue() {
        return postRepository.findAllByActiveTrue()
            .stream()
            .map(post -> new PostResult(post.getId(), post.getName(), post.getLocation()))
            .toList();
    }
}
