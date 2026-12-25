package com.glad.api.employees.internal.web.dto;

import java.util.UUID;

/**
 * UpdateEmployeeResponse
 */
public record UpdateEmployeeResponse(String name, String position, UUID postId) {

}
