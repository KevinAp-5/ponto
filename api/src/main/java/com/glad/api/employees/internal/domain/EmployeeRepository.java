package com.glad.api.employees.internal.domain;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmployeeRepository {

    Employee save(Employee employee);

    Optional<Employee> findById(UUID id);

    Optional<Employee> findByRegistrationNumber(String registrationNumber);

    List<Employee> findAllByPostId(UUID postId);

    List<Employee> findAllByActiveTrue();

    List<Employee> findAllByPostIdAndActiveTrue(UUID postId);

    boolean existsByRegistrationNumber(String registrationNumber);

    Employee saveAndFlush(Employee employee);
}
