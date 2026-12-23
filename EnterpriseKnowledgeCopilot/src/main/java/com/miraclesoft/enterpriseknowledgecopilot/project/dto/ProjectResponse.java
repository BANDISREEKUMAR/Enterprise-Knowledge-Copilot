package com.miraclesoft.enterpriseknowledgecopilot.project.dto;

import java.time.Instant;
import java.util.UUID;

public record ProjectResponse(UUID id, String name, String projectKey, String description, String status,
		UUID createdBy, Instant createdAt) {
}
