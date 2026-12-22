package com.glad.api.employees.internal.web;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("api/v1/employee")
@Slf4j
public class EmployeeController {

    @PostMapping
    public ResponseEntity<EmployeeCreated> create(@RequestBody @Valid CreateEmployeeRequest employee) {
        
        return null;
    }

}
