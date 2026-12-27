package com.glad.api.posts.internal.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.glad.api.posts.internal.domain.Post;

@ExtendWith(MockitoExtension.class)
class PostRepositoryAdapterTest {

    @Mock
    private PostJpaRepository jpaRepository;

    @InjectMocks
    private PostRepositoryAdapter adapter;

    @Test
    void saveMapsAggregateToJpaEntityAndReturnsDomain() {
        Post post = post(UUID.randomUUID(), true);
        when(jpaRepository.save(any(PostJpaEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Post saved = adapter.save(post);

        ArgumentCaptor<PostJpaEntity> captor = ArgumentCaptor.forClass(PostJpaEntity.class);
        verify(jpaRepository).save(captor.capture());
        assertEquals(post.getId(), captor.getValue().getId());
        assertEquals(post.getName(), captor.getValue().getName());
        assertEquals(post.getLocation(), captor.getValue().getLocation());
        assertEquals(post.isActive(), captor.getValue().isActive());
        assertEquals(post.getId(), saved.getId());
    }

    @Test
    void findByIdMapsJpaEntityToDomain() {
        UUID id = UUID.randomUUID();
        when(jpaRepository.findById(id)).thenReturn(Optional.of(jpaEntity(id, true)));

        Post result = adapter.findById(id).orElseThrow();

        assertEquals(id, result.getId());
        assertEquals("Main Post", result.getName());
    }

    @Test
    void findByIdReturnsEmptyWhenJpaRepositoryDoesNotFindPost() {
        UUID id = UUID.randomUUID();
        when(jpaRepository.findById(id)).thenReturn(Optional.empty());

        assertTrue(adapter.findById(id).isEmpty());
    }

    @Test
    void findByNameMapsJpaEntityToDomain() {
        UUID id = UUID.randomUUID();
        when(jpaRepository.findByName("Main Post"))
                .thenReturn(Optional.of(jpaEntity(id, true)));

        assertEquals(id, adapter.findByName("Main Post").orElseThrow().getId());
    }

    @Test
    void findByNameReturnsEmptyWhenJpaRepositoryDoesNotFindPost() {
        when(jpaRepository.findByName("Missing")).thenReturn(Optional.empty());

        assertTrue(adapter.findByName("Missing").isEmpty());
    }

    @Test
    void findAllByActiveTrueMapsEntities() {
        UUID id = UUID.randomUUID();
        when(jpaRepository.findAllByActiveTrue())
                .thenReturn(List.of(jpaEntity(id, true)));

        assertEquals(List.of(id), adapter.findAllByActiveTrue()
                .stream()
                .map(post -> post.getId())
                .toList());
    }

    @Test
    void findAllByActiveTrueReturnsEmptyList() {
        when(jpaRepository.findAllByActiveTrue()).thenReturn(List.of());

        assertTrue(adapter.findAllByActiveTrue().isEmpty());
    }

    @Test
    void existsByIdDelegatesToJpaRepository() {
        UUID id = UUID.randomUUID();
        when(jpaRepository.existsById(id)).thenReturn(true);

        assertTrue(adapter.existsById(id));
    }

    @Test
    void existsByIdReturnsFalseWhenJpaRepositoryDoesNotFindPost() {
        UUID id = UUID.randomUUID();
        when(jpaRepository.existsById(id)).thenReturn(false);

        assertFalse(adapter.existsById(id));
    }

    @Test
    void savePropagatesJpaFailure() {
        RuntimeException failure = new RuntimeException("database unavailable");
        when(jpaRepository.save(any(PostJpaEntity.class))).thenThrow(failure);

        RuntimeException thrown = assertThrows(
                RuntimeException.class,
                () -> adapter.save(post(UUID.randomUUID(), true)));

        assertSame(failure, thrown);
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

    private PostJpaEntity jpaEntity(UUID id, boolean active) {
        return new PostJpaEntity(
                id,
                "Main Post",
                "Building A",
                active,
                Instant.parse("2026-01-01T10:00:00Z"),
                Instant.parse("2026-01-01T11:00:00Z"));
    }
}
