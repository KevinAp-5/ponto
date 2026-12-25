package com.glad.api.employees.internal.infrastructure.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Repository;

import com.glad.api.employees.internal.domain.Employee;
import com.glad.api.employees.internal.domain.EmployeeRepository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class EmployeeRepositoryAdapter implements EmployeeRepository {

    private final EmployeeJpaRepository jpaRepository;

    @Override
    public Employee save(Employee employee) {
        EmployeeJpaEntity entity = jpaRepository.save(EmployeeJpaMapper.toEntity(employee));
        return EmployeeJpaMapper.toDomain(entity);
    }

    @Override
    public Optional<Employee> findById(UUID id) {
        return jpaRepository.findById(id).map(EmployeeJpaMapper::toDomain);
    }

    @Override
    public Optional<Employee> findByRegistrationNumber(String registrationNumber) {
        return jpaRepository.findByRegistrationNumber(registrationNumber)
                .map(EmployeeJpaMapper::toDomain);
    }

    @Override
    public List<Employee> findAllByPostId(UUID postId) {
        return jpaRepository.findAllByPostId(postId).stream()
                .map(EmployeeJpaMapper::toDomain)
                .toList();
    }

    @Override
    public List<Employee> findAllByActiveTrue() {
        return jpaRepository.findAllByActiveTrue().stream()
                .map(EmployeeJpaMapper::toDomain)
                .toList();
    }

    @Override
    public List<Employee> findAllByPostIdAndActiveTrue(UUID postId) {
        return jpaRepository.findAllByPostIdAndActiveTrue(postId).stream()
                .map(EmployeeJpaMapper::toDomain)
                .toList();
    }

    @Override
    public boolean existsByRegistrationNumber(String registrationNumber) {
        return jpaRepository.existsByRegistrationNumber(registrationNumber);
    }

    @Override
    public Employee saveAndFlush(Employee employee) {
        EmployeeJpaEntity entity = jpaRepository.saveAndFlush(EmployeeJpaMapper.toEntity(employee));
        return EmployeeJpaMapper.toDomain(entity);
    }
}
