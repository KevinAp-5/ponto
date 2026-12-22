package com.glad.api.employees.internal.application;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.glad.api.employees.internal.domain.Employee;
import com.glad.api.employees.internal.infrasctructure.EmployeeRepository;
import com.glad.api.employees.internal.web.CreateEmployeeRequest;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    public Employee create(CreateEmployeeRequest employee) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'create'");
    }

    public Employee findByid(UUID id) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'findByid'");
    }

    public Employee findByRegistrationNumber(String registrationNumber) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'findByRegistrationNumber'");
    }

    public List<Employee> findAllByPost(UUID postId) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'findAllByPost'");
    }

    public Employee update(UUID id, Employee employee) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'update'");
    }

    public void deactivate(UUID id) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'deactivate'");
    }
}
