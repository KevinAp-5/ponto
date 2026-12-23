package com.glad.api.employees.internal.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.glad.api.employees.internal.application.EmployeeService;
import com.glad.api.employees.internal.application.exception.PostNotFoundException;
import com.glad.api.employees.internal.application.exception.RegistrationNumberAlreadyExistsException;
import com.glad.api.employees.internal.domain.Employee;

class EmployeeControllerTest {

    private EmployeeService employeeService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        employeeService = mock(EmployeeService.class);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new EmployeeController(employeeService))
                .setControllerAdvice(new EmployeeExceptionHandler())
                .build();
    }

    @Test
    void createReturnsCreatedEmployee() throws Exception {
        UUID employeeId = UUID.randomUUID();
        Employee employee = mock(Employee.class);
        when(employee.getId()).thenReturn(employeeId);
        when(employeeService.create(any(CreateEmployeeRequest.class))).thenReturn(employee);

        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Ana",
                                  "registrationNumber": "123",
                                  "position": "Developer",
                                  "postId": "00000000-0000-0000-0000-000000000001"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string(
                        "Location",
                        "/api/v1/employee/" + employeeId))
                .andExpect(jsonPath("$.id").value(employeeId.toString()));
    }

    @Test
    void createReturnsNotFoundWhenPostDoesNotExist() throws Exception {
        UUID postId = UUID.randomUUID();
        when(employeeService.create(any(CreateEmployeeRequest.class)))
                .thenThrow(new PostNotFoundException(postId));

        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequest(postId)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void createReturnsConflictWhenRegistrationNumberAlreadyExists() throws Exception {
        when(employeeService.create(any(CreateEmployeeRequest.class)))
                .thenThrow(new RegistrationNumberAlreadyExistsException("123"));

        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequest(UUID.randomUUID())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    private String createRequest(UUID postId) {
        return """
                {
                  "name": "Ana",
                  "registrationNumber": "123",
                  "position": "Developer",
                  "postId": "%s"
                }
                """.formatted(postId);
    }
}
