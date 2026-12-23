package com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.dto;

import java.util.UUID;

public record DocumentResponse(UUID id, UUID projectId, String title, String description, String documentType,
		String status, UUID uploadedBy) {
}
