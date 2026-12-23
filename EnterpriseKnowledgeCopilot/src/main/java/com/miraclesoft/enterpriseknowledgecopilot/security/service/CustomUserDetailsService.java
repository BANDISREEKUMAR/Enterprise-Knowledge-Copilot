package com.miraclesoft.enterpriseknowledgecopilot.security.service;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.miraclesoft.enterpriseknowledgecopilot.user.entity.AppUser;
import com.miraclesoft.enterpriseknowledgecopilot.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

	private final UserRepository userRepository;

	@Override
	@Transactional(readOnly = true)
	public UserDetails loadUserByUsername(String email) {

		AppUser appUser = userRepository.findByEmail(email)
				.orElseThrow(() -> new UsernameNotFoundException("User not found"));

		if (!appUser.isActive()) {
			throw new UsernameNotFoundException("User account is inactive");
		}

		return User.builder().username(appUser.getEmail()).password(appUser.getPasswordHash())
				.authorities(appUser.getRoles().stream().map(role -> "ROLE_" + role.getName()).toArray(String[]::new))
				.disabled(!appUser.isActive()).build();
	}
}
