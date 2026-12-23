package com.miraclesoft.enterpriseknowledgecopilot.project.dto;

import java.time.Instant;
import java.util.UUID;

public record ProjectMemberResponse(UUID membershipId, UUID userId, String fullName, String email, String projectRole,
		String membershipStatus, Instant joinedAt) {
}
