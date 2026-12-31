package com.glad.api.auth.internal.domain;

import java.util.Optional;
import java.util.UUID;

public interface UserAccountRepository {
    UserAccount save(UserAccount userAccount);
    Optional<UserAccount> findById(UUID id);
    Optional<UserAccount> findByUsername(String username);
    boolean existsByUsername(String username);
}
