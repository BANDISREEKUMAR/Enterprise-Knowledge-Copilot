package com.miraclesoft.enterpriseknowledgecopilot.project.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateProjectRequest(

		@NotBlank @Size(max = 150) String name,

		@NotBlank @Size(max = 50) String projectKey,

		String description

) {
}
