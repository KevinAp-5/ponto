package com.glad.api.employees.internal.web.dto;

import java.util.UUID;

import com.glad.api.employees.internal.domain.Employee;

public record EmployeeResponse(
        UUID id,
        String name,
        String registrationNumber,
        String position,
        boolean active,
        UUID postId) {

    public static EmployeeResponse from(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getName(),
                employee.getRegistrationNumber(),
                employee.getPosition(),
                employee.isActive(),
                employee.getPostId());
    }
}
