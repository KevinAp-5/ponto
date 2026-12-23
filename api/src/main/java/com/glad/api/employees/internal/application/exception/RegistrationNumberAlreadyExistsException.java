package com.glad.api.employees.internal.application.exception;

public class RegistrationNumberAlreadyExistsException extends RuntimeException {

    public RegistrationNumberAlreadyExistsException(String registrationNumber) {
        super("Registration number already exists: " + registrationNumber);
    }
}
