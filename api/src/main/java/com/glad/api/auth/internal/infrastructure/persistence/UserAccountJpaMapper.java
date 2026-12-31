package com.glad.api.auth.internal.infrastructure.persistence;

import com.glad.api.auth.internal.domain.UserAccount;

final class UserAccountJpaMapper {

    private UserAccountJpaMapper() {
    }

    static UserAccountJpaEntity toEntity(UserAccount userAccount) {
        return new UserAccountJpaEntity(
                userAccount.getId(),
                userAccount.getUsername(),
                userAccount.getRole(),
                userAccount.getPostId(),
                userAccount.isActive(),
                userAccount.isRequiresPasswordChange(),
                userAccount.getPasswordHash(),
                userAccount.getVersion());
    }

    static UserAccount toDomain(UserAccountJpaEntity entity) {
        return UserAccount.restore(
                entity.getId(),
                entity.getUsername(),
                entity.getRole(),
                entity.getPostId(),
                entity.isActive(),
                entity.isRequiresPasswordChange(),
                entity.getPasswordHash(),
                entity.getVersion());
    }
}
