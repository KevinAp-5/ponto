package com.glad.api.posts.internal.application.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.glad.api.posts.internal.application.command.PostCommand;
import com.glad.api.posts.internal.application.exception.PostNotFoundException;
import com.glad.api.posts.internal.application.result.PostResult;
import com.glad.api.posts.internal.domain.Post;
import com.glad.api.posts.internal.domain.PostRepository;

@ExtendWith(MockitoExtension.class)
class PostServiceImplTest {

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private PostServiceImpl postService;

    @Test
    void createSavesAndMapsPost() {
        PostCommand command = new PostCommand("Main Post", "Building A");
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PostResult result = postService.create(command);

        assertEquals("Main Post", result.name());
        assertEquals("Building A", result.location());
        verify(postRepository).save(any(Post.class));
    }

    @Test
    void findByIdReturnsPost() {
        Post post = post(UUID.randomUUID(), true);
        when(postRepository.findById(post.getId())).thenReturn(Optional.of(post));

        assertEquals(post.getId(), postService.findById(post.getId()).id());
    }

    @Test
    void findByIdThrowsWhenPostDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(postRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(PostNotFoundException.class, () -> postService.findById(id));
    }

    @Test
    void findByNameReturnsPost() {
        Post post = post(UUID.randomUUID(), true);
        when(postRepository.findByName("Main Post")).thenReturn(Optional.of(post));

        assertEquals(post.getId(), postService.findByName("Main Post").id());
    }

    @Test
    void findByNameThrowsWhenPostDoesNotExist() {
        when(postRepository.findByName("Missing")).thenReturn(Optional.empty());

        assertThrows(PostNotFoundException.class, () -> postService.findByName("Missing"));
    }

    @Test
    void deactivateChangesActivePost() {
        Post post = post(UUID.randomUUID(), true);
        when(postRepository.findById(post.getId())).thenReturn(Optional.of(post));

        assertTrue(postService.deactivate(post.getId()));
        assertFalse(post.isActive());
        verify(postRepository).save(post);
    }

    @Test
    void deactivateReturnsFalseForInactivePost() {
        Post post = post(UUID.randomUUID(), false);
        when(postRepository.findById(post.getId())).thenReturn(Optional.of(post));

        assertFalse(postService.deactivate(post.getId()));
        verify(postRepository, never()).save(any(Post.class));
    }

    @Test
    void findAllByActiveTrueMapsPosts() {
        Post post = post(UUID.randomUUID(), true);
        when(postRepository.findAllByActiveTrue()).thenReturn(List.of(post));

        assertEquals(List.of(post.getId()), postService.findAllByActiveTrue()
                .stream()
                .map(PostResult::id)
                .toList());
    }

    private Post post(UUID id, boolean active) {
        return Post.restore(
                id,
                "Main Post",
                "Building A",
                active,
                Instant.parse("2026-01-01T10:00:00Z"),
                Instant.parse("2026-01-01T11:00:00Z"));
    }
}
