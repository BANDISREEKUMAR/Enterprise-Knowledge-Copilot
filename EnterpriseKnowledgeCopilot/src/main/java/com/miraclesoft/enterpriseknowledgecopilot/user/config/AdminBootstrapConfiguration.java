package com.miraclesoft.enterpriseknowledgecopilot.user.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.miraclesoft.enterpriseknowledgecopilot.user.service.AdminBootstrapService;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class AdminBootstrapConfiguration {

	private final AdminBootstrapService adminBootstrapService;

	@Bean
	public ApplicationRunner initializePlatformAdmin(@Value("${app.bootstrap.admin.email:}") String email,
			@Value("${app.bootstrap.admin.password:}") String password,
			@Value("${app.bootstrap.admin.name:Platform Administrator}") String fullName) {

		return args -> adminBootstrapService.createAdmin(email, password, fullName);
	}
}
