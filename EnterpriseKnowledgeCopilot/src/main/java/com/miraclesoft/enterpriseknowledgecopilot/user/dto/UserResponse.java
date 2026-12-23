package com.miraclesoft.enterpriseknowledgecopilot.user.dto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record UserResponse(UUID id, String employeeCode, String fullName, String email, String department,
		String designation, boolean active, List<String> roles, Instant createdAt) {
}
