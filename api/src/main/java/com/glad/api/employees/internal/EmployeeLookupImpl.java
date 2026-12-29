package com.glad.api.employees.internal;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.glad.api.employees.EmployeeData;
import com.glad.api.employees.EmployeeLookup;
import com.glad.api.employees.internal.domain.EmployeeRepository;

import jakarta.transaction.Transactional;

@Service
public class EmployeeLookupImpl implements EmployeeLookup {

    @Autowired
    private EmployeeRepository employeeRepository;

    public EmployeeLookupImpl(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    @Transactional
    public Optional<EmployeeData> findById(UUID employeeId) {
        return employeeRepository.findById(employeeId)
                .map(employee -> new EmployeeData(employee.getId(), employee.getPostId(), employee.isActive()));
    }

    @Override
    public List<EmployeeData> findAllByPostIdAndActiveTrue(UUID postId) {
        return employeeRepository.findAllByPostIdAndActiveTrue(postId).stream()
                .map(employee -> new EmployeeData(employee.getId(), employee.getPostId(), employee.isActive()))
                .toList();
    }
}
