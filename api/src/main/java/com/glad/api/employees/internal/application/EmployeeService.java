package com.glad.api.employees.internal.application;

import java.util.List;
import java.util.UUID;

import com.glad.api.employees.internal.application.command.CreateEmployeeCommand;
import com.glad.api.employees.internal.application.command.UpdateEmployeeCommand;
import com.glad.api.employees.internal.application.result.EmployeeCreatedResult;
import com.glad.api.employees.internal.application.result.EmployeeResult;
import com.glad.api.employees.internal.application.result.UpdateEmployeeResult;


public interface EmployeeService {
    public EmployeeCreatedResult create(CreateEmployeeCommand request);

    public EmployeeResult findById(UUID id);

    public EmployeeResult findByRegistrationNumber(String registrationNumber);

    public List<EmployeeResult> findAllByPost(UUID postId);

    public UpdateEmployeeResult update(UUID id, UpdateEmployeeCommand command);
   
    public void deactivate(UUID id);
    
}
