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
import com.glad.api.employees.internal.application.result.EmployeeResult;
import com.glad.api.employees.internal.application.result.UpdateEmployeeResult;
import com.glad.api.employees.internal.web.dto.CreateEmployeeRequest;
import com.glad.api.employees.internal.web.dto.EmployeeCreated;
import com.glad.api.employees.internal.web.dto.EmployeeResponse;
import com.glad.api.employees.internal.web.dto.UpdateEmployeeRequest;
import com.glad.api.employees.internal.web.dto.UpdateEmployeeResponse;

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
        EmployeeResult result = employeeService.findById(id);
        return ResponseEntity.ok(toEmployeeResponse(result));
    }

    @GetMapping("/registration/{registrationNumber}")
    public ResponseEntity<EmployeeResponse> findByRegistrationNumber(
            @PathVariable String registrationNumber) {
        EmployeeResult result = employeeService.findByRegistrationNumber(registrationNumber);
        return ResponseEntity.ok(toEmployeeResponse(result));
    }

    @GetMapping("/post/{postId}")
    public ResponseEntity<List<EmployeeResponse>> findAllByPost(@PathVariable UUID postId) {
        List<EmployeeResult> employeeResults = employeeService.findAllByPost(postId);
        List<EmployeeResponse> employees = employeeResults.stream()
                .map(EmployeeController::toEmployeeResponse)
                .toList();

        return ResponseEntity.ok(employees);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UpdateEmployeeResponse> update(@PathVariable UUID id,
        @RequestBody @Valid UpdateEmployeeRequest request) {
        
        UpdateEmployeeCommand command = toUpdateEmployeeCommand(request);
        UpdateEmployeeResult result = employeeService.update(id, command);
        UpdateEmployeeResponse response = new UpdateEmployeeResponse(
                result.name(),
                result.position(),
                result.postId()
        );
        return ResponseEntity.ok(response);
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

    private static EmployeeResponse toEmployeeResponse(EmployeeResult result) {
        return new EmployeeResponse(
                result.id(),
                result.name(),
                result.registrationNumber(),
                result.position(),
                result.active(),
                result.postId()
        );
    }
}
