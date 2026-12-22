package com.glad.api.employees.internal.infrasctructure;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.glad.api.employees.internal.domain.Employee;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, UUID>{

    Optional<Employee> findByRegistrationNumber(String registrationNumber);
    List<Employee> findAllByPostId(UUID postId);
    List<Employee> findAllByActiveTrue();
    List<Employee> findAllByPostIdAndActiveTrue(UUID postId);
    boolean existsByRegistrationNumber(String registrationNumber);
}
