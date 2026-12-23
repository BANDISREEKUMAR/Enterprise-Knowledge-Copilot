package com.miraclesoft.enterpriseknowledgecopilot.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(

		@NotBlank @Size(max = 150) String fullName,

		@NotBlank @Email String email,

		@NotBlank @Size(min = 8, max = 100) String password,

		@Size(max = 50) String employeeCode,

		@Size(max = 100) String department,

		@Size(max = 100) String designation

) {
}
