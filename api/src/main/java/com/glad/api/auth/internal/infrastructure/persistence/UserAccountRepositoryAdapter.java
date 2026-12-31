package com.glad.api.auth.internal.infrastructure.persistence;

import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.glad.api.auth.internal.domain.UserAccount;
import com.glad.api.auth.internal.domain.UserAccountRepository;
import com.glad.api.auth.internal.domain.UsernameNormalizer;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class UserAccountRepositoryAdapter implements UserAccountRepository {

    private final UserAccountJpaRepository jpaRepository;

    @Override
    public UserAccount save(UserAccount userAccount) {
        UserAccountJpaEntity entity = jpaRepository.saveAndFlush(
                UserAccountJpaMapper.toEntity(userAccount));
        return UserAccountJpaMapper.toDomain(entity);
    }

    @Override
    public Optional<UserAccount> findById(UUID id) {
        return jpaRepository.findById(id)
                .map(UserAccountJpaMapper::toDomain);
    }

    @Override
    public Optional<UserAccount> findByUsername(String username) {
        String normalizedUsername = UsernameNormalizer.normalize(username);
        return jpaRepository.findByUsernameIgnoreCase(normalizedUsername)
                .map(UserAccountJpaMapper::toDomain);
    }

    @Override
    public boolean existsByUsername(String username) {
        String normalizedUsername = UsernameNormalizer.normalize(username);
        return jpaRepository.existsByUsernameIgnoreCase(normalizedUsername);
    }
}
