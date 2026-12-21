package com.glad.api.posts;

import java.util.UUID;

public interface PostLookup {

	boolean existsById(UUID postId);
}
