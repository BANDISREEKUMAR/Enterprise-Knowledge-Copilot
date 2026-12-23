package com.miraclesoft.enterpriseknowledgecopilot.authentication.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.miraclesoft.enterpriseknowledgecopilot.authentication.dto.LoginRequest;
import com.miraclesoft.enterpriseknowledgecopilot.authentication.dto.LoginResponse;
import com.miraclesoft.enterpriseknowledgecopilot.security.service.JwtService;
import com.miraclesoft.enterpriseknowledgecopilot.user.entity.AppUser;
import com.miraclesoft.enterpriseknowledgecopilot.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

	private final AuthenticationManager authenticationManager;
	private final UserRepository userRepository;
	private final JwtService jwtService;

	@Value("${app.security.jwt.expiration}")
	private long expiration;

	@Transactional(readOnly = true)
	public LoginResponse login(LoginRequest request) {

		try {
			authenticationManager
					.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
		} catch (AuthenticationException exception) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
		}

		AppUser user = userRepository.findByEmail(request.email())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));

		List<String> roles = user.getRoles().stream().map(role -> role.getName()).toList();

		String token = jwtService.generateToken(user);

		return new LoginResponse(token, "Bearer", expiration / 1000, user.getId(), user.getFullName(), user.getEmail(),
				roles);
	}
}
