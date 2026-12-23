package com.glad.api.employees.internal.web;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.glad.api.employees.internal.application.EmployeeService;
import com.glad.api.employees.internal.application.command.CreateEmployeeCommand;
import com.glad.api.employees.internal.application.command.UpdateEmployeeCommand;
import com.glad.api.employees.internal.application.result.EmployeeCreatedResult;
import com.glad.api.employees.internal.application.result.UpdateEmployeeResult;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("api/v1/employee")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @PostMapping
    public ResponseEntity<EmployeeCreated> create(@RequestBody @Valid CreateEmployeeRequest request) {
        CreateEmployeeCommand command = toCreateEmployeeCommand(request);
        EmployeeCreatedResult result = employeeService.create(command);
        return ResponseEntity
                .created(URI.create("/api/v1/employee/" + result.id()))
                .body(new EmployeeCreated(result.id()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(EmployeeResponse.from(employeeService.findById(id)));
    }

    @GetMapping("/registration/{registrationNumber}")
    public ResponseEntity<EmployeeResponse> findByRegistrationNumber(
            @PathVariable String registrationNumber) {
        return ResponseEntity.ok(
                EmployeeResponse.from(employeeService.findByRegistrationNumber(registrationNumber)));
    }

    @GetMapping("/post/{postId}")
    public ResponseEntity<List<EmployeeResponse>> findAllByPost(@PathVariable UUID postId) {
        List<EmployeeResponse> employees = employeeService.findAllByPost(postId)
                .stream()
                .map(EmployeeResponse::from)
                .toList();  

        return ResponseEntity.ok(employees);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmployeeResponse> update(
            @PathVariable UUID id,
            @RequestBody @Valid UpdateEmployeeRequest request) {
        UpdateEmployeeCommand command = toUpdateEmployeeCommand(request);
        UpdateEmployeeResult result = employeeService.update(id, command);
        return ResponseEntity.ok(EmployeeResponse.from(result));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<Void> deactivate(@PathVariable UUID id) {
        employeeService.deactivate(id);
        return ResponseEntity.noContent().build();
    }

    private static CreateEmployeeCommand toCreateEmployeeCommand(CreateEmployeeRequest request) {
        return new CreateEmployeeCommand(
                request.name(),
                request.registrationNumber(),
                request.position(),
                request.postId()
        );
    }

    private static UpdateEmployeeCommand toUpdateEmployeeCommand(UpdateEmployeeRequest request) {
        return new UpdateEmployeeCommand(
                request.name(),
                request.position(),
                request.postId()
        );
    }
}
