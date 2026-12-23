package com.miraclesoft.enterpriseknowledgecopilot.user.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.miraclesoft.enterpriseknowledgecopilot.user.dto.CreateUserRequest;
import com.miraclesoft.enterpriseknowledgecopilot.user.dto.UserResponse;
import com.miraclesoft.enterpriseknowledgecopilot.user.service.UserManagementService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PLATFORM_ADMIN')")
public class UserManagementController {

	private final UserManagementService userManagementService;

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public UserResponse createUser(@Valid @RequestBody CreateUserRequest request) {

		return userManagementService.createUser(request);
	}

	@GetMapping
	public List<UserResponse> getAllUsers() {
		return userManagementService.getAllUsers();
	}

	@GetMapping("/{userId}")
	public UserResponse getUser(@PathVariable UUID userId) {
		return userManagementService.getUser(userId);
	}

	@PatchMapping("/{userId}/status")
	public UserResponse updateUserStatus(@PathVariable UUID userId, @RequestParam boolean active) {

		return userManagementService.updateUserStatus(userId, active);
	}
}
