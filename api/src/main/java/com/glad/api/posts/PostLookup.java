package com.glad.api.posts;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PostLookup {

	Optional<PostData> findById(UUID id);
	Optional<PostData> findByName(String name);
	boolean existsById(UUID id);
	List<PostData> findAllByActiveTrue();
}
