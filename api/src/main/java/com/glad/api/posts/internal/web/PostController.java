package com.glad.api.posts.internal.web;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.glad.api.posts.internal.application.PostService;
import com.glad.api.posts.internal.application.command.PostCommand;
import com.glad.api.posts.internal.web.dto.CreatePostRequest;
import com.glad.api.posts.internal.web.dto.CreatePostResponse;
import com.glad.api.posts.internal.web.dto.PostResponse;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("api/v1/post")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @PostMapping
    public ResponseEntity<CreatePostResponse> create(@RequestBody @Valid CreatePostRequest request) {
        var result = postService.create(toCommand(request));
        CreatePostResponse response = new CreatePostResponse(
                result.id(),
                result.name(),
                result.location());

        return ResponseEntity
                .created(URI.create("/api/v1/post/" + result.id()))
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PostResponse> findById(@PathVariable UUID id) {
        var result = postService.findById(id);
        return ResponseEntity.ok(new PostResponse(result.id(), result.name(), result.location()));
    }

    @GetMapping
    public ResponseEntity<List<PostResponse>> findAllPosts() {
        List<PostResponse> result = postService.findAllByActiveTrue()
                .stream()
                .map(post -> new PostResponse(post.id(), post.name(), post.location()))
                .toList();
        return ResponseEntity.ok(result);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Boolean> deleteById(@PathVariable UUID id) {
        return ResponseEntity.ok(postService.deactivate(id));
    }

    private PostCommand toCommand(CreatePostRequest request) {
        return new PostCommand(request.name(), request.location());
    }
}
