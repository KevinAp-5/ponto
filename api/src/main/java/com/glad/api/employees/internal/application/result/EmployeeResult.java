package com.glad.api.employees.internal.application.result;

import java.util.UUID;

public record EmployeeResult(
        UUID id,
        String name,
        String registrationNumber,
        String position,
        boolean active,
        UUID postId
) {

}
