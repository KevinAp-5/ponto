package com.glad.api.employees.internal.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import com.glad.api.employees.internal.application.command.CreateEmployeeCommand;
import com.glad.api.employees.internal.application.command.UpdateEmployeeCommand;
import com.glad.api.employees.internal.application.exception.EmployeeNotFoundException;
import com.glad.api.employees.internal.application.exception.EmployeePostNotFoundException;
import com.glad.api.employees.internal.application.exception.RegistrationNumberAlreadyExistsException;
import com.glad.api.employees.internal.application.impl.EmployeeServiceImpl;
import com.glad.api.employees.internal.application.result.EmployeeCreatedResult;
import com.glad.api.employees.internal.application.result.EmployeeResult;
import com.glad.api.employees.internal.application.result.UpdateEmployeeResult;
import com.glad.api.employees.internal.domain.Employee;
import com.glad.api.employees.internal.domain.EmployeeRepository;
import com.glad.api.posts.PostLookup;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private PostLookup postLookup;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    @Test
    void createSavesEmployeeForExistingPost() {
        UUID postId = UUID.randomUUID();
        CreateEmployeeCommand command = new CreateEmployeeCommand(
                "Ana",
                "123",
                "Developer",
                postId);

        when(postLookup.existsById(postId)).thenReturn(true);
        when(employeeRepository.existsByRegistrationNumber("123")).thenReturn(false);
        when(employeeRepository.saveAndFlush(any(Employee.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        EmployeeCreatedResult result = employeeService.create(command);

        ArgumentCaptor<Employee> employeeCaptor = ArgumentCaptor.forClass(Employee.class);
        verify(employeeRepository).saveAndFlush(employeeCaptor.capture());
        Employee savedEmployee = employeeCaptor.getValue();

        assertEquals(savedEmployee.getId(), result.id());
        assertEquals("Ana", savedEmployee.getName());
        assertEquals("123", savedEmployee.getRegistrationNumber());
        assertEquals(postId, savedEmployee.getPostId());
    }

    @Test
    void createTranslatesConstraintViolationToRegistrationNumberAlreadyExists() {
        UUID postId = UUID.randomUUID();
        CreateEmployeeCommand command = new CreateEmployeeCommand(
                "Ana",
                "123",
                "Developer",
                postId);

        when(postLookup.existsById(postId)).thenReturn(true);
        when(employeeRepository.existsByRegistrationNumber("123")).thenReturn(false);
        when(employeeRepository.saveAndFlush(any(Employee.class)))
                .thenThrow(new DataIntegrityViolationException("duplicate registration number"));

        assertThrows(
                RegistrationNumberAlreadyExistsException.class,
                () -> employeeService.create(command));
    }

    @Test
    void createPropagatesUnexpectedPersistenceFailure() {
        UUID postId = UUID.randomUUID();
        CreateEmployeeCommand command = new CreateEmployeeCommand(
                "Ana",
                "123",
                "Developer",
                postId);
        IllegalStateException persistenceFailure = new IllegalStateException("database unavailable");

        when(postLookup.existsById(postId)).thenReturn(true);
        when(employeeRepository.existsByRegistrationNumber("123")).thenReturn(false);
        when(employeeRepository.saveAndFlush(any(Employee.class))).thenThrow(persistenceFailure);

        IllegalStateException thrown = assertThrows(
                IllegalStateException.class,
                () -> employeeService.create(command));

        assertSame(persistenceFailure, thrown);
    }

    @Test
    void createThrowsWhenPostDoesNotExist() {
        UUID postId = UUID.randomUUID();
        CreateEmployeeCommand command = new CreateEmployeeCommand(
                "Ana",
                "123",
                "Developer",
                postId);

        when(postLookup.existsById(postId)).thenReturn(false);

        assertThrows(EmployeePostNotFoundException.class, () -> employeeService.create(command));
        verify(employeeRepository, never()).existsByRegistrationNumber(any());
        verify(employeeRepository, never()).saveAndFlush(any(Employee.class));
    }

    @Test
    void createThrowsWhenRegistrationNumberAlreadyExists() {
        UUID postId = UUID.randomUUID();
        CreateEmployeeCommand command = new CreateEmployeeCommand(
                "Ana",
                "123",
                "Developer",
                postId);

        when(postLookup.existsById(postId)).thenReturn(true);
        when(employeeRepository.existsByRegistrationNumber("123")).thenReturn(true);

        assertThrows(
                RegistrationNumberAlreadyExistsException.class,
                () -> employeeService.create(command));
        verify(employeeRepository, never()).saveAndFlush(any(Employee.class));
    }

    @Test
    void findByIdReturnsExistingEmployee() {
        UUID employeeId = UUID.randomUUID();
        Employee employee = employee("123", UUID.randomUUID());
        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));

        assertEquals(employeeResult(employee), employeeService.findById(employeeId));
    }

    @Test
    void findByIdThrowsWhenEmployeeDoesNotExist() {
        UUID employeeId = UUID.randomUUID();
        when(employeeRepository.findById(employeeId)).thenReturn(Optional.empty());

        assertThrows(EmployeeNotFoundException.class, () -> employeeService.findById(employeeId));
    }

    @Test
    void findByRegistrationNumberReturnsExistingEmployee() {
        Employee employee = employee("123", UUID.randomUUID());
        when(employeeRepository.findByRegistrationNumber("123")).thenReturn(Optional.of(employee));

        assertEquals(employeeResult(employee), employeeService.findByRegistrationNumber("123"));
    }

    @Test
    void findByRegistrationNumberThrowsWhenEmployeeDoesNotExist() {
        when(employeeRepository.findByRegistrationNumber("123")).thenReturn(Optional.empty());

        assertThrows(
                EmployeeNotFoundException.class,
                () -> employeeService.findByRegistrationNumber("123"));
    }

    @Test
    void findAllByPostReturnsEmployeesForExistingPost() {
        UUID postId = UUID.randomUUID();
        Employee employee = employee("123", postId);
        when(postLookup.existsById(postId)).thenReturn(true);
        when(employeeRepository.findAllByPostId(postId)).thenReturn(List.of(employee));

        assertEquals(List.of(employeeResult(employee)), employeeService.findAllByPost(postId));
    }

    @Test
    void findAllByPostReturnsMultipleMappedEmployees() {
        UUID postId = UUID.randomUUID();
        Employee first = employee("123", postId);
        Employee second = employee("456", postId);
        when(postLookup.existsById(postId)).thenReturn(true);
        when(employeeRepository.findAllByPostId(postId)).thenReturn(List.of(first, second));

        assertEquals(
                List.of(employeeResult(first), employeeResult(second)),
                employeeService.findAllByPost(postId));
    }

    @Test
    void findAllByPostReturnsEmptyList() {
        UUID postId = UUID.randomUUID();
        when(postLookup.existsById(postId)).thenReturn(true);
        when(employeeRepository.findAllByPostId(postId)).thenReturn(List.of());

        assertEquals(List.of(), employeeService.findAllByPost(postId));
    }

    @Test
    void findAllByPostThrowsWhenPostDoesNotExist() {
        UUID postId = UUID.randomUUID();
        when(postLookup.existsById(postId)).thenReturn(false);

        assertThrows(EmployeePostNotFoundException.class, () -> employeeService.findAllByPost(postId));
        verify(employeeRepository, never()).findAllByPostId(postId);
    }

    @Test
    void updateChangesAllowedFields() {
        UUID employeeId = UUID.randomUUID();
        UUID oldPostId = UUID.randomUUID();
        UUID newPostId = UUID.randomUUID();
        Employee employee = Employee.create(
                "Ana",
                "123",
                "Developer",
                oldPostId,
                Instant.now());
        UpdateEmployeeCommand command = new UpdateEmployeeCommand(
                "Ana Silva",
                "Lead Developer",
                newPostId);

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));
        when(postLookup.existsById(newPostId)).thenReturn(true);
        when(employeeRepository.save(employee)).thenReturn(employee);

        UpdateEmployeeResult updated = employeeService.update(employeeId, command);

        assertEquals("Ana Silva", updated.name());
        assertEquals("Lead Developer", updated.position());
        assertEquals(newPostId, updated.postId());
        verify(employeeRepository).save(employee);
    }

    @Test
    void updateThrowsWhenEmployeeDoesNotExist() {
        UUID employeeId = UUID.randomUUID();
        UpdateEmployeeCommand command = new UpdateEmployeeCommand(
                "Ana Silva",
                "Lead Developer",
                UUID.randomUUID());
        when(employeeRepository.findById(employeeId)).thenReturn(Optional.empty());

        assertThrows(
                EmployeeNotFoundException.class,
                () -> employeeService.update(employeeId, command));
        verifyNoInteractions(postLookup);
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void updateThrowsWhenPostDoesNotExist() {
        UUID employeeId = UUID.randomUUID();
        UUID postId = UUID.randomUUID();
        UUID oldPostId = UUID.randomUUID();
        Employee employee = employee("123", oldPostId);
        UpdateEmployeeCommand command = new UpdateEmployeeCommand(
                "Ana Silva",
                "Lead Developer",
                postId);

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));
        when(postLookup.existsById(postId)).thenReturn(false);

        assertThrows(
                EmployeePostNotFoundException.class,
                () -> employeeService.update(employeeId, command));
        assertEquals("Ana", employee.getName());
        assertEquals("Developer", employee.getPosition());
        assertEquals(oldPostId, employee.getPostId());
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void updatePropagatesPersistenceFailure() {
        UUID employeeId = UUID.randomUUID();
        UUID postId = UUID.randomUUID();
        Employee employee = employee("123", UUID.randomUUID());
        UpdateEmployeeCommand command = new UpdateEmployeeCommand(
                "Ana Silva",
                "Lead Developer",
                postId);
        IllegalStateException persistenceFailure = new IllegalStateException("database unavailable");

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));
        when(postLookup.existsById(postId)).thenReturn(true);
        when(employeeRepository.save(employee)).thenThrow(persistenceFailure);

        IllegalStateException thrown = assertThrows(
                IllegalStateException.class,
                () -> employeeService.update(employeeId, command));

        assertSame(persistenceFailure, thrown);
    }

    @Test
    void deactivateMarksEmployeeAsInactive() {
        UUID employeeId = UUID.randomUUID();
        Employee employee = Employee.create(
                "Ana",
                "123",
                "Dona da coteweb",
                UUID.randomUUID(),
                Instant.now());

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(employee)).thenReturn(employee);

        employeeService.deactivate(employeeId);

        assertFalse(employee.isActive());
        verify(employeeRepository).save(employee);
    }

    @Test
    void deactivateThrowsWhenEmployeeDoesNotExist() {
        UUID employeeId = UUID.randomUUID();
        when(employeeRepository.findById(employeeId)).thenReturn(Optional.empty());

        assertThrows(
                EmployeeNotFoundException.class,
                () -> employeeService.deactivate(employeeId));
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void deactivatePropagatesPersistenceFailure() {
        UUID employeeId = UUID.randomUUID();
        Employee employee = employee("123", UUID.randomUUID());
        IllegalStateException persistenceFailure = new IllegalStateException("database unavailable");

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(employee)).thenThrow(persistenceFailure);

        IllegalStateException thrown = assertThrows(
                IllegalStateException.class,
                () -> employeeService.deactivate(employeeId));

        assertSame(persistenceFailure, thrown);
        assertFalse(employee.isActive());
    }

    private Employee employee(String registrationNumber, UUID postId) {
        return Employee.create(
                "Ana",
                registrationNumber,
                "Developer",
                postId,
                Instant.now());
    }

    private EmployeeResult employeeResult(Employee employee) {
        return new EmployeeResult(
                employee.getId(),
                employee.getName(),
                employee.getRegistrationNumber(),
                employee.getPosition(),
                employee.isActive(),
                employee.getPostId());
    }
}
