package com.glad.api.employees.internal.infrastructure.persistence;

import com.glad.api.employees.internal.domain.Employee;

final class EmployeeJpaMapper {

    private EmployeeJpaMapper() {
    }

    static EmployeeJpaEntity toEntity(Employee employee) {
        return new EmployeeJpaEntity(
                employee.getId(),
                employee.getName(),
                employee.getRegistrationNumber(),
                employee.getPosition(),
                employee.getPostId(),
                employee.isActive(),
                employee.getCreatedAt(),
                employee.getUpdatedAt());
    }

    static Employee toDomain(EmployeeJpaEntity entity) {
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
}
