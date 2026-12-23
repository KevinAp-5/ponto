package com.glad.api.employees.internal.application.exception;

import java.util.UUID;

public class EmployeeNotFoundException extends RuntimeException {

    public EmployeeNotFoundException(UUID id) {
        super("Employee not found: " + id);
    }

    public EmployeeNotFoundException(String registrationNumber) {
        super("Employee not found for registration number: " + registrationNumber);
    }
}
