package com.glad.api.posts.internal;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.glad.api.posts.PostData;
import com.glad.api.posts.PostLookup;
import com.glad.api.posts.internal.domain.PostRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PostLookupImpl implements PostLookup{

    private final PostRepository postRepository;

    @Override
    public Optional<PostData> findById(UUID id) {
        return postRepository.findById(id)
            .map(post -> new PostData(post.getId(), post.getName(), post.getLocation()));
    }

    @Override
    public Optional<PostData> findByName(String name) {
        return postRepository.findByName(name)
            .map(post -> new PostData(post.getId(), post.getName(), post.getLocation()));
    }

    @Override
    public boolean existsById(UUID id) {
        return postRepository.existsById(id);
    }

    @Override
    public List<PostData> findAllByActiveTrue() {
        return postRepository.findAllByActiveTrue()
            .stream()
            .map(post -> new PostData(post.getId(), post.getName(), post.getLocation()))
            .toList();
    }

}
