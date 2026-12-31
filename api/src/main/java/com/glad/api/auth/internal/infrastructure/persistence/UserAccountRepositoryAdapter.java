package com.glad.api.auth.internal.infrastructure.persistence;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

import com.glad.api.auth.internal.domain.UserAccount;
import com.glad.api.auth.internal.domain.UserAccountRepository;
import com.glad.api.auth.internal.domain.UsernameConflictException;
import com.glad.api.auth.internal.domain.UsernameNormalizer;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class UserAccountRepositoryAdapter implements UserAccountRepository {

    private final UserAccountJpaRepository jpaRepository;

    @Override
    public UserAccount save(UserAccount userAccount) {
        try {
            UserAccountJpaEntity entity = jpaRepository.saveAndFlush(
                    UserAccountJpaMapper.toEntity(userAccount));
            return UserAccountJpaMapper.toDomain(entity);
        } catch (DataIntegrityViolationException exception) {
            if (hasConstraint(exception, "uk_user_account_username")) {
                throw new UsernameConflictException(userAccount.getUsername());
            }
            throw exception;
        }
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

    private boolean hasConstraint(Throwable exception, String constraintName) {
        Throwable current = exception;
        while (current != null) {
            if (current instanceof ConstraintViolationException violation
                    && constraintName.equalsIgnoreCase(violation.getConstraintName())) {
                return true;
            }
            if (current.getMessage() != null
                    && current.getMessage().toLowerCase(Locale.ROOT)
                            .contains(constraintName.toLowerCase(Locale.ROOT))) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }
}