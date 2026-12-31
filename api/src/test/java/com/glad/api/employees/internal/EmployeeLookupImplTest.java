package com.glad.api.employees.internal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.glad.api.employees.EmployeeData;
import com.glad.api.employees.internal.domain.Employee;
import com.glad.api.employees.internal.domain.EmployeeRepository;

@ExtendWith(MockitoExtension.class)
class EmployeeLookupImplTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Test
    void findByIdReturnsPublicEmployeeData() {
        UUID employeeId = UUID.randomUUID();
        UUID postId = UUID.randomUUID();
        Employee employee = Employee.restore(
                employeeId,
                "Ana",
                "123",
                "Developer",
                postId,
                true,
                Instant.parse("2026-12-25T10:00:00Z"),
                Instant.parse("2026-12-25T11:00:00Z"));
        when(employeeRepository.findById(employeeId)).thenReturn(Optional.of(employee));

        EmployeeLookupImpl lookup = new EmployeeLookupImpl(employeeRepository);
        Optional<EmployeeData> result = lookup.findById(employeeId);

        assertTrue(result.isPresent());
        assertEquals(new EmployeeData(employeeId, postId, true), result.orElseThrow());
        verify(employeeRepository).findById(employeeId);
    }

    @Test
    void findByIdReturnsEmptyWhenEmployeeDoesNotExist() {
        UUID employeeId = UUID.randomUUID();
        when(employeeRepository.findById(employeeId)).thenReturn(Optional.empty());

        EmployeeLookupImpl lookup = new EmployeeLookupImpl(employeeRepository);
        Optional<EmployeeData> result = lookup.findById(employeeId);

        assertTrue(result.isEmpty());
        verify(employeeRepository).findById(employeeId);
    }
}
