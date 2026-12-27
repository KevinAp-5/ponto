package com.glad.api.posts.internal.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.glad.api.posts.internal.application.PostService;
import com.glad.api.posts.internal.application.command.PostCommand;
import com.glad.api.posts.internal.application.exception.PostNotFoundException;
import com.glad.api.posts.internal.application.result.PostResult;

class PostControllerTest {

    private PostService postService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        postService = mock(PostService.class);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new PostController(postService))
                .setControllerAdvice(new PostExceptionHandler())
                .build();
    }

    @Test
    void createReturnsPost() throws Exception {
        UUID id = UUID.randomUUID();
        when(postService.create(any(PostCommand.class)))
                .thenReturn(new PostResult(id, "Main Post", "Building A"));

        mockMvc.perform(post("/api/v1/post")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Main Post",
                                  "location": "Building A"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/post/" + id))
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Main Post"));

        ArgumentCaptor<PostCommand> commandCaptor = ArgumentCaptor.forClass(PostCommand.class);
        verify(postService).create(commandCaptor.capture());
        assertEquals("Main Post", commandCaptor.getValue().name());
        assertEquals("Building A", commandCaptor.getValue().location());
    }

    @Test
    void createRejectsBlankFields() throws Exception {
        mockMvc.perform(post("/api/v1/post")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "location": ""
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createRejectsMalformedJson() throws Exception {
        mockMvc.perform(post("/api/v1/post")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void findByIdReturnsPost() throws Exception {
        UUID id = UUID.randomUUID();
        when(postService.findById(id))
                .thenReturn(new PostResult(id, "Main Post", "Building A"));

        mockMvc.perform(get("/api/v1/post/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()));
    }

    @Test
    void findByIdReturnsNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(postService.findById(id)).thenThrow(new PostNotFoundException(id));

        mockMvc.perform(get("/api/v1/post/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void findByIdRejectsInvalidUuid() throws Exception {
        mockMvc.perform(get("/api/v1/post/not-a-uuid"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void findAllPostsReturnsPosts() throws Exception {
        UUID id = UUID.randomUUID();
        when(postService.findAllByActiveTrue())
                .thenReturn(List.of(new PostResult(id, "Main Post", "Building A")));

        mockMvc.perform(get("/api/v1/post"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id.toString()));
    }

    @Test
    void findAllPostsReturnsEmptyList() throws Exception {
        when(postService.findAllByActiveTrue()).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/post"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void deleteByIdReturnsServiceResult() throws Exception {
        UUID id = UUID.randomUUID();
        when(postService.deactivate(id)).thenReturn(true);

        mockMvc.perform(delete("/api/v1/post/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(true));

        verify(postService).deactivate(id);
    }

    @Test
    void deleteByIdReturnsFalseWhenPostIsAlreadyInactive() throws Exception {
        UUID id = UUID.randomUUID();
        when(postService.deactivate(id)).thenReturn(false);

        mockMvc.perform(delete("/api/v1/post/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value(false));
    }

    @Test
    void deleteByIdReturnsNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(postService.deactivate(id)).thenThrow(new PostNotFoundException(id));

        mockMvc.perform(delete("/api/v1/post/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
