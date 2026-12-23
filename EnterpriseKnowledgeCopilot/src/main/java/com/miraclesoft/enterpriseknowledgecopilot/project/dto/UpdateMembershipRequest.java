package com.miraclesoft.enterpriseknowledgecopilot.project.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateMembershipRequest(

		@NotBlank String projectRole,

		@NotBlank String membershipStatus

) {
}
