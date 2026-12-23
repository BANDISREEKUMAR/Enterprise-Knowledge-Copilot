package com.miraclesoft.enterpriseknowledgecopilot.health.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/health")
public class HealthController {

	@GetMapping
	public ResponseEntity<Map<String, Object>> health() {

		Map<String, Object> response = Map.of("status", "UP", "application", "Enterprise Knowledge Copilot",
				"timestamp", Instant.now().toString());
		return ResponseEntity.ok(response);
	}
}
