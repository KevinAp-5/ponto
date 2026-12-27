package com.glad.api.employees;

import java.util.UUID;

public record EmployeeData(UUID id, UUID postId, boolean active) {
}
