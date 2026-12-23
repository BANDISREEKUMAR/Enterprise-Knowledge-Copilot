package com.miraclesoft.enterpriseknowledgecopilot.user.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.miraclesoft.enterpriseknowledgecopilot.user.entity.AppRole;
import com.miraclesoft.enterpriseknowledgecopilot.user.entity.AppUser;
import com.miraclesoft.enterpriseknowledgecopilot.user.repository.RoleRepository;
import com.miraclesoft.enterpriseknowledgecopilot.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminBootstrapService {

	private final UserRepository userRepository;
	private final RoleRepository roleRepository;
	private final PasswordEncoder passwordEncoder;

	@Transactional
	public void createAdmin(String email, String password, String fullName) {

		if (email.isBlank() || password.isBlank()) {
			return;
		}

		if (userRepository.existsByEmail(email)) {
			return;
		}

		AppRole adminRole = roleRepository.findByName("PLATFORM_ADMIN")
				.orElseThrow(() -> new IllegalStateException("PLATFORM_ADMIN role not found"));

		AppUser admin = new AppUser();
		admin.setFullName(fullName);
		admin.setEmail(email);
		admin.setPasswordHash(passwordEncoder.encode(password));
		admin.setActive(true);
		admin.getRoles().add(adminRole);

		userRepository.save(admin);
	}
}
