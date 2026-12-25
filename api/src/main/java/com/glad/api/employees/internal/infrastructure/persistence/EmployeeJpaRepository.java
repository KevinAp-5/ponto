package com.glad.api.employees.internal.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeJpaRepository extends JpaRepository<EmployeeJpaEntity, UUID> {

    Optional<EmployeeJpaEntity> findByRegistrationNumber(String registrationNumber);

    List<EmployeeJpaEntity> findAllByPostId(UUID postId);

    List<EmployeeJpaEntity> findAllByActiveTrue();

    List<EmployeeJpaEntity> findAllByPostIdAndActiveTrue(UUID postId);

    boolean existsByRegistrationNumber(String registrationNumber);
}
