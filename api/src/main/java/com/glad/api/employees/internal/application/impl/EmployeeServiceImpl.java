package com.glad.api.employees.internal.application.impl;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.glad.api.employees.internal.application.EmployeeService;
import com.glad.api.employees.internal.application.command.CreateEmployeeCommand;
import com.glad.api.employees.internal.application.command.UpdateEmployeeCommand;
import com.glad.api.employees.internal.application.exception.EmployeeNotFoundException;
import com.glad.api.employees.internal.application.exception.EmployeePostNotFoundException;
import com.glad.api.employees.internal.application.exception.RegistrationNumberAlreadyExistsException;
import com.glad.api.employees.internal.application.mapper.ResultMapper;
import com.glad.api.employees.internal.application.result.EmployeeCreatedResult;
import com.glad.api.employees.internal.application.result.EmployeeResult;
import com.glad.api.employees.internal.application.result.UpdateEmployeeResult;
import com.glad.api.employees.internal.domain.Employee;
import com.glad.api.employees.internal.domain.EmployeeRepository;
import com.glad.api.posts.PostLookup;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final PostLookup postLookup;

    @Transactional
    public EmployeeCreatedResult create(CreateEmployeeCommand request) {
        validatePost(request.postId());
        ensureRegistrationNumberIsAvailable(request.registrationNumber());

        Employee employee = Employee.create(
                request.name(),
                request.registrationNumber(),
                request.position(),
                request.postId(),
                Instant.now());

        try {
            Employee employeeSaved = employeeRepository.saveAndFlush(employee);
            return new EmployeeCreatedResult(employeeSaved.getId());
        } catch (DataIntegrityViolationException e) {
            throw new RegistrationNumberAlreadyExistsException(request.registrationNumber());
        }

    }

    public EmployeeResult findById(UUID id) {
        return ResultMapper.employeeToEmployeeResult(employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id)));
    }

    public EmployeeResult findByRegistrationNumber(String registrationNumber) {
        return ResultMapper.employeeToEmployeeResult(employeeRepository.findByRegistrationNumber(registrationNumber)
                .orElseThrow(() -> new EmployeeNotFoundException(registrationNumber)));
    }

    public List<EmployeeResult> findAllByPost(UUID postId) {
        validatePost(postId);
        return employeeRepository.findAllByPostId(postId).stream()
                .map(ResultMapper::employeeToEmployeeResult)
                .collect(Collectors.toList());
    }

    @Transactional
    public UpdateEmployeeResult update(UUID id, UpdateEmployeeCommand command) {
        Employee employee = findByIdInternal(id);
        validatePost(command.postId());

        Instant now = Instant.now();
        employee.rename(command.name(), now);
        employee.changePosition(command.position(), now);
        employee.changePost(command.postId(), now);

        Employee employeeSave = employeeRepository.save(employee);
        return new UpdateEmployeeResult(employeeSave.getName(), employeeSave.getPosition(), employeeSave.getPostId());
    }

    @Transactional
    public void deactivate(UUID id) {
        Employee employee = findByIdInternal(id);
        employee.deactivate(Instant.now());
        employeeRepository.save(employee);
    }

    private void validatePost(UUID postId) {
        if (!postLookup.existsById(postId)) {
            throw new EmployeePostNotFoundException(postId);
        }
    }

    private void ensureRegistrationNumberIsAvailable(String registrationNumber) {
        if (employeeRepository.existsByRegistrationNumber(registrationNumber)) {
            throw new RegistrationNumberAlreadyExistsException(registrationNumber);
        }
    }

    private Employee findByIdInternal(UUID id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException(id));
    }
}
