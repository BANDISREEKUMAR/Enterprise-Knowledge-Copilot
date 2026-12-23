package com.miraclesoft.enterpriseknowledgecopilot.security.service;

import java.time.Instant;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.miraclesoft.enterpriseknowledgecopilot.user.entity.AppUser;

@Service
public class JwtService {

	private final JwtEncoder jwtEncoder;
	private final long expiration;

	public JwtService(JwtEncoder jwtEncoder, @Value("${app.security.jwt.expiration}") long expiration) {
		this.jwtEncoder = jwtEncoder;
		this.expiration = expiration;
	}

	public String generateToken(AppUser user) {

		Instant now = Instant.now();

		List<String> roles = user.getRoles().stream().map(role -> role.getName()).toList();

		JwtClaimsSet claims = JwtClaimsSet.builder().issuer("enterprise-knowledge-copilot").issuedAt(now)
				.expiresAt(now.plusMillis(expiration)).subject(user.getEmail()).claim("userId", user.getId().toString())
				.claim("roles", roles).build();

		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();

		return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
	}
}
