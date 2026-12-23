package com.glad.api.employees.internal.web;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import com.glad.api.employees.internal.application.EmployeeService;
import com.glad.api.employees.internal.domain.Employee;

@RestController
@RequestMapping("api/v1/employee")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping
    public ResponseEntity<EmployeeCreated> create(@RequestBody @Valid CreateEmployeeRequest request) {
        Employee employee = employeeService.create(request);
        EmployeeCreated response = new EmployeeCreated(employee.getId());

        return ResponseEntity
                .created(URI.create("/api/v1/employee/" + employee.getId()))
                .body(response);
    }

}
