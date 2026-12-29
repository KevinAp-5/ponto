package com.glad.api.employees;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmployeeLookup {

	Optional<EmployeeData> findById(UUID employeeId);
	List<EmployeeData> findAllByPostIdAndActiveTrue(UUID postId);
}
