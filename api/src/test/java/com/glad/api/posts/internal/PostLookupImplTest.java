package com.glad.api.posts.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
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

import com.glad.api.posts.internal.domain.Post;
import com.glad.api.posts.internal.domain.PostRepository;

@ExtendWith(MockitoExtension.class)
class PostLookupImplTest {

    @Mock
    private PostRepository postRepository;

    @InjectMocks
    private PostLookupImpl postLookup;

    @Test
    void findByIdReturnsPublicPostData() {
        Post post = post(UUID.randomUUID());
        when(postRepository.findById(post.getId())).thenReturn(Optional.of(post));

        assertEquals(post.getId(), postLookup.findById(post.getId()).orElseThrow().id());
    }

    @Test
    void findByIdReturnsEmptyWhenPostDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(postRepository.findById(id)).thenReturn(Optional.empty());

        assertTrue(postLookup.findById(id).isEmpty());
    }

    @Test
    void findByNameReturnsPublicPostData() {
        Post post = post(UUID.randomUUID());
        when(postRepository.findByName("Main Post")).thenReturn(Optional.of(post));

        assertEquals(post.getId(), postLookup.findByName("Main Post").orElseThrow().id());
    }

    @Test
    void findByNameReturnsEmptyWhenPostDoesNotExist() {
        when(postRepository.findByName("Missing")).thenReturn(Optional.empty());

        assertTrue(postLookup.findByName("Missing").isEmpty());
    }

    @Test
    void existsByIdDelegatesToRepository() {
        UUID id = UUID.randomUUID();
        when(postRepository.existsById(id)).thenReturn(true);

        assertTrue(postLookup.existsById(id));
    }

    @Test
    void existsByIdReturnsFalseWhenPostDoesNotExist() {
        UUID id = UUID.randomUUID();
        when(postRepository.existsById(id)).thenReturn(false);

        assertFalse(postLookup.existsById(id));
    }

    @Test
    void findAllByActiveTrueMapsPosts() {
        Post post = post(UUID.randomUUID());
        when(postRepository.findAllByActiveTrue()).thenReturn(List.of(post));

        assertEquals(1, postLookup.findAllByActiveTrue().size());
        assertFalse(postLookup.findAllByActiveTrue().isEmpty());
    }

    @Test
    void findAllByActiveTrueReturnsEmptyList() {
        when(postRepository.findAllByActiveTrue()).thenReturn(List.of());

        assertTrue(postLookup.findAllByActiveTrue().isEmpty());
    }

    private Post post(UUID id) {
        return Post.restore(
                id,
                "Main Post",
                "Building A",
                true,
                Instant.parse("2026-01-01T10:00:00Z"),
                Instant.parse("2026-01-01T11:00:00Z"));
    }
}
