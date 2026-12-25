package com.glad.api.employees.internal.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.glad.api.employees.internal.domain.Employee;

@ExtendWith(MockitoExtension.class)
class EmployeeRepositoryAdapterTest {

    private static final Instant CREATED_AT = Instant.parse("2026-12-25T10:00:00Z");
    private static final Instant UPDATED_AT = Instant.parse("2026-12-25T11:00:00Z");

    @Mock
    private EmployeeJpaRepository jpaRepository;

    @InjectMocks
    private EmployeeRepositoryAdapter adapter;

    @Test
    void saveMapsAggregateToJpaEntityAndReturnsDomain() {
        Employee employee = employee();
        when(jpaRepository.save(any(EmployeeJpaEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Employee saved = adapter.save(employee);

        ArgumentCaptor<EmployeeJpaEntity> entityCaptor = ArgumentCaptor.forClass(EmployeeJpaEntity.class);
        verify(jpaRepository).save(entityCaptor.capture());
        assertJpaEntity(employee, entityCaptor.getValue());
        assertEmployee(employee, saved);
    }

    @Test
    void findByIdMapsJpaEntityToDomain() {
        UUID employeeId = UUID.randomUUID();
        EmployeeJpaEntity entity = jpaEntity(employeeId, UUID.randomUUID(), true);
        when(jpaRepository.findById(employeeId)).thenReturn(Optional.of(entity));

        Optional<Employee> result = adapter.findById(employeeId);

        assertTrue(result.isPresent());
        assertEmployee(employee(entity), result.orElseThrow());
    }

    @Test
    void findByIdReturnsEmptyWhenJpaRepositoryReturnsEmpty() {
        UUID employeeId = UUID.randomUUID();
        when(jpaRepository.findById(employeeId)).thenReturn(Optional.empty());

        assertTrue(adapter.findById(employeeId).isEmpty());
    }

    @Test
    void findByRegistrationNumberMapsJpaEntityToDomain() {
        EmployeeJpaEntity entity = jpaEntity(UUID.randomUUID(), UUID.randomUUID(), true);
        when(jpaRepository.findByRegistrationNumber("123")).thenReturn(Optional.of(entity));

        Optional<Employee> result = adapter.findByRegistrationNumber("123");

        assertTrue(result.isPresent());
        assertEmployee(employee(entity), result.orElseThrow());
    }

    @Test
    void findByRegistrationNumberReturnsEmptyWhenJpaRepositoryReturnsEmpty() {
        when(jpaRepository.findByRegistrationNumber("123")).thenReturn(Optional.empty());

        assertTrue(adapter.findByRegistrationNumber("123").isEmpty());
    }

    @Test
    void findAllByPostIdMapsAllJpaEntitiesToDomain() {
        UUID postId = UUID.randomUUID();
        EmployeeJpaEntity first = jpaEntity(UUID.randomUUID(), postId, true);
        EmployeeJpaEntity second = jpaEntity(UUID.randomUUID(), postId, false);
        when(jpaRepository.findAllByPostId(postId)).thenReturn(List.of(first, second));

        List<Employee> result = adapter.findAllByPostId(postId);

        assertEquals(2, result.size());
        assertEmployee(employee(first), result.get(0));
        assertEmployee(employee(second), result.get(1));
    }

    @Test
    void findAllByPostIdReturnsEmptyList() {
        UUID postId = UUID.randomUUID();
        when(jpaRepository.findAllByPostId(postId)).thenReturn(List.of());

        assertTrue(adapter.findAllByPostId(postId).isEmpty());
    }

    @Test
    void findAllByActiveTrueMapsAllJpaEntitiesToDomain() {
        EmployeeJpaEntity active = jpaEntity(UUID.randomUUID(), UUID.randomUUID(), true);
        when(jpaRepository.findAllByActiveTrue()).thenReturn(List.of(active));

        List<Employee> result = adapter.findAllByActiveTrue();

        assertEquals(1, result.size());
        assertEmployee(employee(active), result.get(0));
    }

    @Test
    void findAllByPostIdAndActiveTrueMapsAllJpaEntitiesToDomain() {
        UUID postId = UUID.randomUUID();
        EmployeeJpaEntity active = jpaEntity(UUID.randomUUID(), postId, true);
        when(jpaRepository.findAllByPostIdAndActiveTrue(postId)).thenReturn(List.of(active));

        List<Employee> result = adapter.findAllByPostIdAndActiveTrue(postId);

        assertEquals(1, result.size());
        assertEmployee(employee(active), result.get(0));
    }

    @Test
    void existsByRegistrationNumberReturnsJpaRepositoryResult() {
        when(jpaRepository.existsByRegistrationNumber("123")).thenReturn(true);
        assertTrue(adapter.existsByRegistrationNumber("123"));

        when(jpaRepository.existsByRegistrationNumber("456")).thenReturn(false);
        assertFalse(adapter.existsByRegistrationNumber("456"));
    }

    @Test
    void saveAndFlushMapsAggregateAndDelegatesToJpaRepository() {
        Employee employee = employee();
        when(jpaRepository.saveAndFlush(any(EmployeeJpaEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Employee saved = adapter.saveAndFlush(employee);

        ArgumentCaptor<EmployeeJpaEntity> entityCaptor = ArgumentCaptor.forClass(EmployeeJpaEntity.class);
        verify(jpaRepository).saveAndFlush(entityCaptor.capture());
        assertJpaEntity(employee, entityCaptor.getValue());
        assertEmployee(employee, saved);
    }

    private Employee employee() {
        return Employee.restore(
                UUID.randomUUID(),
                "Ana",
                "123",
                "Developer",
                UUID.randomUUID(),
                true,
                CREATED_AT,
                UPDATED_AT);
    }

    private Employee employee(EmployeeJpaEntity entity) {
        return Employee.restore(
                entity.getId(),
                entity.getName(),
                entity.getRegistrationNumber(),
                entity.getPosition(),
                entity.getPostId(),
                entity.isActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt());
    }

    private EmployeeJpaEntity jpaEntity(UUID employeeId, UUID postId, boolean active) {
        return new EmployeeJpaEntity(
                employeeId,
                "Ana",
                "123",
                "Developer",
                postId,
                active,
                CREATED_AT,
                UPDATED_AT);
    }

    private void assertJpaEntity(Employee employee, EmployeeJpaEntity entity) {
        assertEquals(employee.getId(), entity.getId());
        assertEquals(employee.getName(), entity.getName());
        assertEquals(employee.getRegistrationNumber(), entity.getRegistrationNumber());
        assertEquals(employee.getPosition(), entity.getPosition());
        assertEquals(employee.getPostId(), entity.getPostId());
        assertEquals(employee.isActive(), entity.isActive());
        assertEquals(employee.getCreatedAt(), entity.getCreatedAt());
        assertEquals(employee.getUpdatedAt(), entity.getUpdatedAt());
    }

    private void assertEmployee(Employee expected, Employee actual) {
        assertEquals(expected.getId(), actual.getId());
        assertEquals(expected.getName(), actual.getName());
        assertEquals(expected.getRegistrationNumber(), actual.getRegistrationNumber());
        assertEquals(expected.getPosition(), actual.getPosition());
        assertEquals(expected.getPostId(), actual.getPostId());
        assertEquals(expected.isActive(), actual.isActive());
        assertEquals(expected.getCreatedAt(), actual.getCreatedAt());
        assertEquals(expected.getUpdatedAt(), actual.getUpdatedAt());
    }
}
