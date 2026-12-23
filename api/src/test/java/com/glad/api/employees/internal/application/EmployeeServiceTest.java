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

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.glad.api.employees.internal.application.exception.EmployeeNotFoundException;
import com.glad.api.employees.internal.application.exception.PostNotFoundException;
import com.glad.api.employees.internal.application.exception.RegistrationNumberAlreadyExistsException;
import com.glad.api.employees.internal.domain.Employee;
import com.glad.api.employees.internal.infrasctructure.EmployeeRepository;
import com.glad.api.employees.internal.web.CreateEmployeeRequest;
import com.glad.api.employees.internal.web.UpdateEmployeeRequest;
import com.glad.api.posts.PostLookup;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private PostLookup postLookup;

    @InjectMocks
    private EmployeeService employeeService;

    @Test
    void createSavesEmployeeForExistingPost() {
        UUID postId = UUID.randomUUID();
        CreateEmployeeRequest request = new CreateEmployeeRequest(
                "Ana",
                "123",
                "Developer",
                postId);

        when(postLookup.existsById(postId)).thenReturn(true);
        when(employeeRepository.existsByRegistrationNumber("123")).thenReturn(false);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Employee employee = employeeService.create(request);

        assertEquals("Ana", employee.getName());
        assertEquals("123", employee.getRegistrationNumber());
        assertEquals(postId, employee.getPostId());
        verify(employeeRepository).save(employee);
    }

    @Test
    void createThrowsWhenPostDoesNotExist() {
        UUID postId = UUID.randomUUID();
        CreateEmployeeRequest request = new CreateEmployeeRequest(
                "Ana",
                "123",
                "Developer",
                postId);

        when(postLookup.existsById(postId)).thenReturn(false);

        assertThrows(PostNotFoundException.class, () -> employeeService.create(request));
        verify(employeeRepository, never()).existsByRegistrationNumber(any());
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void createThrowsWhenRegistrationNumberAlreadyExists() {
        UUID postId = UUID.randomUUID();
        CreateEmployeeRequest request = new CreateEmployeeRequest(
                "Ana",
                "123",
                "Developer",
                postId);

        when(postLookup.existsById(postId)).thenReturn(true);
        when(employeeRepository.existsByRegistrationNumber("123")).thenReturn(true);

        assertThrows(
                RegistrationNumberAlreadyExistsException.class,
                () -> employeeService.create(request));
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void findByIdReturnsExistingEmployee() {
        UUID employeeId = UUID.randomUUID();
        Employee employee = employee("123", UUID.randomUUID());
        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));

        assertSame(employee, employeeService.findById(employeeId));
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

        assertSame(employee, employeeService.findByRegistrationNumber("123"));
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

        assertEquals(List.of(employee), employeeService.findAllByPost(postId));
    }

    @Test
    void findAllByPostThrowsWhenPostDoesNotExist() {
        UUID postId = UUID.randomUUID();
        when(postLookup.existsById(postId)).thenReturn(false);

        assertThrows(PostNotFoundException.class, () -> employeeService.findAllByPost(postId));
        verify(employeeRepository, never()).findAllByPostId(postId);
    }

    @Test
    void updateChangesAllowedFields() {
        UUID employeeId = UUID.randomUUID();
        UUID oldPostId = UUID.randomUUID();
        UUID newPostId = UUID.randomUUID();
        Employee employee = new Employee(
                "Ana",
                "123",
                "Developer",
                oldPostId);
        UpdateEmployeeRequest request = new UpdateEmployeeRequest(
                "Ana Silva",
                "Lead Developer",
                newPostId);

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));
        when(postLookup.existsById(newPostId)).thenReturn(true);
        when(employeeRepository.save(employee)).thenReturn(employee);

        Employee updated = employeeService.update(employeeId, request);

        assertEquals("Ana Silva", updated.getName());
        assertEquals("Lead Developer", updated.getPosition());
        assertEquals(newPostId, updated.getPostId());
        verify(employeeRepository).save(employee);
    }

    @Test
    void updateThrowsWhenEmployeeDoesNotExist() {
        UUID employeeId = UUID.randomUUID();
        UpdateEmployeeRequest request = new UpdateEmployeeRequest(
                "Ana Silva",
                "Lead Developer",
                UUID.randomUUID());
        when(employeeRepository.findById(employeeId)).thenReturn(Optional.empty());

        assertThrows(
                EmployeeNotFoundException.class,
                () -> employeeService.update(employeeId, request));
        verifyNoInteractions(postLookup);
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void updateThrowsWhenPostDoesNotExist() {
        UUID employeeId = UUID.randomUUID();
        UUID postId = UUID.randomUUID();
        UUID oldPostId = UUID.randomUUID();
        Employee employee = employee("123", oldPostId);
        UpdateEmployeeRequest request = new UpdateEmployeeRequest(
                "Ana Silva",
                "Lead Developer",
                postId);

        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));
        when(postLookup.existsById(postId)).thenReturn(false);

        assertThrows(
                PostNotFoundException.class,
                () -> employeeService.update(employeeId, request));
        assertEquals("Ana", employee.getName());
        assertEquals("Developer", employee.getPosition());
        assertEquals(oldPostId, employee.getPostId());
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void deactivateMarksEmployeeAsInactive() {
        UUID employeeId = UUID.randomUUID();
        Employee employee = new Employee(
                "Ana",
                "123",
                "Dona da coteweb",
                UUID.randomUUID());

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

    private Employee employee(String registrationNumber, UUID postId) {
        return new Employee(
                "Ana",
                registrationNumber,
                "Developer",
                postId);
    }
}
