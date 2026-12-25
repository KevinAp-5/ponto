package com.glad.api.employees.internal.application.mapper;

import com.glad.api.employees.internal.application.result.EmployeeResult;
import com.glad.api.employees.internal.domain.Employee;

public final class ResultMapper {

    public static EmployeeResult employeeToEmployeeResult(Employee employeeResult) {
        return new EmployeeResult(
                employeeResult.getId(),
                employeeResult.getName(),
                employeeResult.getRegistrationNumber(),
                employeeResult.getPosition(),
                employeeResult.isActive(),
                employeeResult.getPostId()
        );
    }
}
