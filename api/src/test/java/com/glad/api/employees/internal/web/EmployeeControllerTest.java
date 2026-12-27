package com.glad.api.employees.internal.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.glad.api.employees.internal.application.EmployeeService;
import com.glad.api.employees.internal.application.command.CreateEmployeeCommand;
import com.glad.api.employees.internal.application.command.UpdateEmployeeCommand;
import com.glad.api.employees.internal.application.exception.EmployeeNotFoundException;
import com.glad.api.employees.internal.application.exception.EmployeePostNotFoundException;
import com.glad.api.employees.internal.application.exception.RegistrationNumberAlreadyExistsException;
import com.glad.api.employees.internal.application.result.EmployeeCreatedResult;
import com.glad.api.employees.internal.application.result.EmployeeResult;
import com.glad.api.employees.internal.application.result.UpdateEmployeeResult;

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
        when(employeeService.create(any(CreateEmployeeCommand.class)))
                .thenReturn(new EmployeeCreatedResult(employeeId));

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

        ArgumentCaptor<CreateEmployeeCommand> commandCaptor =
                ArgumentCaptor.forClass(CreateEmployeeCommand.class);
        verify(employeeService).create(commandCaptor.capture());
        CreateEmployeeCommand command = commandCaptor.getValue();
        assertEquals("Ana", command.name());
        assertEquals("123", command.registrationNumber());
        assertEquals("Developer", command.position());
        assertEquals(UUID.fromString("00000000-0000-0000-0000-000000000001"), command.postId());
    }

    @Test
    void createReturnsNotFoundWhenPostDoesNotExist() throws Exception {
        UUID postId = UUID.randomUUID();
        when(employeeService.create(any(CreateEmployeeCommand.class)))
                .thenThrow(new EmployeePostNotFoundException(postId));

        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequest(postId)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void createReturnsConflictWhenRegistrationNumberAlreadyExists() throws Exception {
        when(employeeService.create(any(CreateEmployeeCommand.class)))
                .thenThrow(new RegistrationNumberAlreadyExistsException("123"));

        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createRequest(UUID.randomUUID())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void createRejectsInvalidRequest() throws Exception {
        mockMvc.perform(post("/api/v1/employee")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "registrationNumber": "",
                                  "position": "",
                                  "postId": null
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(employeeService);
    }

    @Test
    void findByIdReturnsEmployee() throws Exception {
        UUID employeeId = UUID.randomUUID();
        EmployeeResult result = employeeResult(employeeId, "123", UUID.randomUUID());
        when(employeeService.findById(employeeId)).thenReturn(result);

        mockMvc.perform(get("/api/v1/employee/{id}", employeeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(employeeId.toString()))
                .andExpect(jsonPath("$.name").value("Ana"))
                .andExpect(jsonPath("$.registrationNumber").value("123"))
                .andExpect(jsonPath("$.position").value("Developer"))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.createdAt").doesNotExist())
                .andExpect(jsonPath("$.updatedAt").doesNotExist());
    }

    @Test
    void findByIdReturnsNotFoundWhenEmployeeDoesNotExist() throws Exception {
        UUID employeeId = UUID.randomUUID();
        when(employeeService.findById(employeeId))
                .thenThrow(new EmployeeNotFoundException(employeeId));

        mockMvc.perform(get("/api/v1/employee/{id}", employeeId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void findByRegistrationNumberReturnsEmployee() throws Exception {
        EmployeeResult result = employeeResult(UUID.randomUUID(), "123", UUID.randomUUID());
        when(employeeService.findByRegistrationNumber("123")).thenReturn(result);

        mockMvc.perform(get("/api/v1/employee/registration/{registrationNumber}", "123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.registrationNumber").value("123"));
    }

    @Test
    void findByRegistrationNumberReturnsNotFoundWhenEmployeeDoesNotExist() throws Exception {
        when(employeeService.findByRegistrationNumber("missing"))
                .thenThrow(new EmployeeNotFoundException("missing"));

        mockMvc.perform(get("/api/v1/employee/registration/{registrationNumber}", "missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void findAllByPostReturnsEmployees() throws Exception {
        UUID postId = UUID.randomUUID();
        EmployeeResult result = employeeResult(UUID.randomUUID(), "123", postId);
        when(employeeService.findAllByPost(postId)).thenReturn(List.of(result));

        mockMvc.perform(get("/api/v1/employee/post/{postId}", postId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].registrationNumber").value("123"))
                .andExpect(jsonPath("$[0].postId").value(postId.toString()));
    }

    @Test
    void findAllByPostReturnsEmptyList() throws Exception {
        UUID postId = UUID.randomUUID();
        when(employeeService.findAllByPost(postId)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/employee/post/{postId}", postId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void findAllByPostReturnsNotFoundWhenPostDoesNotExist() throws Exception {
        UUID postId = UUID.randomUUID();
        when(employeeService.findAllByPost(postId))
                .thenThrow(new EmployeePostNotFoundException(postId));

        mockMvc.perform(get("/api/v1/employee/post/{postId}", postId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void updateReturnsUpdatedEmployee() throws Exception {
        UUID employeeId = UUID.randomUUID();
        UUID postId = UUID.randomUUID();
        when(employeeService.update(any(UUID.class), any(UpdateEmployeeCommand.class)))
                .thenReturn(new UpdateEmployeeResult(
                        "Ana Silva",
                        "Lead Developer",
                        postId));

        mockMvc.perform(put("/api/v1/employee/{id}", employeeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateRequest(postId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ana Silva"))
                .andExpect(jsonPath("$.position").value("Lead Developer"))
                .andExpect(jsonPath("$.postId").value(postId.toString()));

        ArgumentCaptor<UpdateEmployeeCommand> commandCaptor =
                ArgumentCaptor.forClass(UpdateEmployeeCommand.class);
        verify(employeeService).update(any(UUID.class), commandCaptor.capture());
        UpdateEmployeeCommand command = commandCaptor.getValue();
        assertEquals("Ana Silva", command.name());
        assertEquals("Lead Developer", command.position());
        assertEquals(postId, command.postId());
    }

    @Test
    void updateRejectsInvalidRequest() throws Exception {
        UUID employeeId = UUID.randomUUID();

        mockMvc.perform(put("/api/v1/employee/{id}", employeeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "",
                                  "position": "",
                                  "postId": null
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(employeeService);
    }

    @Test
    void updateReturnsNotFoundWhenEmployeeDoesNotExist() throws Exception {
        UUID employeeId = UUID.randomUUID();
        UUID postId = UUID.randomUUID();
        when(employeeService.update(any(UUID.class), any(UpdateEmployeeCommand.class)))
                .thenThrow(new EmployeeNotFoundException(employeeId));

        mockMvc.perform(put("/api/v1/employee/{id}", employeeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateRequest(postId)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void updateReturnsNotFoundWhenPostDoesNotExist() throws Exception {
        UUID employeeId = UUID.randomUUID();
        UUID postId = UUID.randomUUID();
        when(employeeService.update(any(UUID.class), any(UpdateEmployeeCommand.class)))
                .thenThrow(new EmployeePostNotFoundException(postId));

        mockMvc.perform(put("/api/v1/employee/{id}", employeeId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updateRequest(postId)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void deactivateReturnsNoContent() throws Exception {
        UUID employeeId = UUID.randomUUID();

        mockMvc.perform(patch("/api/v1/employee/{id}/deactivate", employeeId))
                .andExpect(status().isNoContent());

        verify(employeeService).deactivate(employeeId);
    }

    @Test
    void deactivateReturnsNotFoundWhenEmployeeDoesNotExist() throws Exception {
        UUID employeeId = UUID.randomUUID();
        doThrow(new EmployeeNotFoundException(employeeId))
                .when(employeeService)
                .deactivate(employeeId);

        mockMvc.perform(patch("/api/v1/employee/{id}/deactivate", employeeId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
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

    private String updateRequest(UUID postId) {
        return """
                {
                  "name": "Ana Silva",
                  "position": "Lead Developer",
                  "postId": "%s"
                }
                """.formatted(postId);
    }

    private EmployeeResult employeeResult(UUID employeeId, String registrationNumber, UUID postId) {
        return new EmployeeResult(
                employeeId,
                "Ana",
                registrationNumber,
                "Developer",
                true,
                postId);
    }
}
