package com.glad.api.employees.internal.application;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.glad.api.employees.internal.application.command.CreateEmployeeCommand;
import com.glad.api.employees.internal.application.command.UpdateEmployeeCommand;
import com.glad.api.employees.internal.application.exception.EmployeeNotFoundException;
import com.glad.api.employees.internal.application.exception.PostNotFoundException;
import com.glad.api.employees.internal.application.exception.RegistrationNumberAlreadyExistsException;
import com.glad.api.employees.internal.application.result.EmployeeCreatedResult;
import com.glad.api.employees.internal.application.result.UpdateEmployeeResult;
import com.glad.api.employees.internal.domain.Employee;
import com.glad.api.employees.internal.infrasctructure.EmployeeRepository;
import com.glad.api.posts.PostLookup;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final PostLookup postLookup;

    @Transactional
    public EmployeeCreatedResult create(CreateEmployeeCommand request) {
        validatePost(request.postId());
        ensureRegistrationNumberIsAvailable(request.registrationNumber());

        Employee employee = new Employee(
                request.name(),
                request.registrationNumber(),
                request.position(),
                request.postId());

        return new EmployeeCreatedResult(employeeRepository.save(employee).getId());

    }

    public Employee findById(UUID id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
    }

    public Employee findByRegistrationNumber(String registrationNumber) {
        return employeeRepository.findByRegistrationNumber(registrationNumber)
                .orElseThrow(() -> new EmployeeNotFoundException(registrationNumber));
    }

    public List<Employee> findAllByPost(UUID postId) {
        validatePost(postId);
        return employeeRepository.findAllByPostId(postId);
    }

    @Transactional
    public UpdateEmployeeResult update(UUID id, UpdateEmployeeCommand command) {
        Employee employee = findById(id);
        validatePost(command.postId());

        employee.setName(command.name());
        employee.setPosition(command.position());
        employee.changePost(command.postId());

        Employee employeeSave = employeeRepository.save(employee);
        return new UpdateEmployeeResult(employeeSave.getName(), employeeSave.getPosition(), employeeSave.getPostId());
    }

    @Transactional
    public void deactivate(UUID id) {
        Employee employee = findById(id);
        employee.setActive(false);
        employeeRepository.save(employee);
    }

    private void validatePost(UUID postId) {
        if (!postLookup.existsById(postId)) {
            throw new PostNotFoundException(postId);
        }
    }

    private void ensureRegistrationNumberIsAvailable(String registrationNumber) {
        if (employeeRepository.existsByRegistrationNumber(registrationNumber)) {
            throw new RegistrationNumberAlreadyExistsException(registrationNumber);
        }
    }
}
