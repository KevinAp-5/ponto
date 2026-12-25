package com.glad.api.employees.internal.web.dto;

import java.util.UUID;

public record EmployeeResponse(
        UUID id,
        String name,
        String registrationNumber,
        String position,
        boolean active,
        UUID postId) {

}
