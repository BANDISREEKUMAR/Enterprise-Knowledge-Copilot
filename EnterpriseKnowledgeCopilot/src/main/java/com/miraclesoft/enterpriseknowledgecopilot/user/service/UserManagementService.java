package com.miraclesoft.enterpriseknowledgecopilot.user.service;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.miraclesoft.enterpriseknowledgecopilot.user.dto.CreateUserRequest;
import com.miraclesoft.enterpriseknowledgecopilot.user.dto.UserResponse;
import com.miraclesoft.enterpriseknowledgecopilot.user.entity.AppRole;
import com.miraclesoft.enterpriseknowledgecopilot.user.entity.AppUser;
import com.miraclesoft.enterpriseknowledgecopilot.user.repository.RoleRepository;
import com.miraclesoft.enterpriseknowledgecopilot.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserManagementService {

	private final UserRepository userRepository;
	private final RoleRepository roleRepository;
	private final PasswordEncoder passwordEncoder;

	@Transactional
	public UserResponse createUser(CreateUserRequest request) {

		if (userRepository.existsByEmail(request.email())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Email is already registered");
		}

		if (request.employeeCode() != null && !request.employeeCode().isBlank()
				&& userRepository.findByEmployeeCode(request.employeeCode()).isPresent()) {

			throw new ResponseStatusException(HttpStatus.CONFLICT, "Employee code already exists");
		}

		AppRole employeeRole = roleRepository.findByName("EMPLOYEE")
				.orElseThrow(() -> new IllegalStateException("EMPLOYEE role not configured"));

		AppUser user = new AppUser();
		user.setFullName(request.fullName());
		user.setEmail(request.email().toLowerCase().trim());
		user.setPasswordHash(passwordEncoder.encode(request.password()));
		user.setEmployeeCode(request.employeeCode());
		user.setDepartment(request.department());
		user.setDesignation(request.designation());
		user.setActive(true);
		user.getRoles().add(employeeRole);

		return toResponse(userRepository.save(user));
	}

	@Transactional(readOnly = true)
	public List<UserResponse> getAllUsers() {

		return userRepository.findAll().stream().map(this::toResponse).toList();
	}

	@Transactional(readOnly = true)
	public UserResponse getUser(UUID userId) {

		AppUser user = findUser(userId);
		return toResponse(user);
	}

	@Transactional
	public UserResponse updateUserStatus(UUID userId, boolean active) {

		AppUser user = findUser(userId);
		user.setActive(active);

		return toResponse(userRepository.save(user));
	}

	private AppUser findUser(UUID userId) {

		return userRepository.findById(userId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
	}

	private UserResponse toResponse(AppUser user) {

		List<String> roles = user.getRoles().stream().map(AppRole::getName).toList();

		return new UserResponse(user.getId(), user.getEmployeeCode(), user.getFullName(), user.getEmail(),
				user.getDepartment(), user.getDesignation(), user.isActive(), roles, user.getCreatedAt());
	}
}
