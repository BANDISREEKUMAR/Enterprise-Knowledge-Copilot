package com.miraclesoft.enterpriseknowledgecopilot.project.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.miraclesoft.enterpriseknowledgecopilot.project.dto.AddProjectMemberRequest;
import com.miraclesoft.enterpriseknowledgecopilot.project.dto.CreateProjectRequest;
import com.miraclesoft.enterpriseknowledgecopilot.project.dto.ProjectMemberResponse;
import com.miraclesoft.enterpriseknowledgecopilot.project.dto.ProjectResponse;
import com.miraclesoft.enterpriseknowledgecopilot.project.dto.UpdateMembershipRequest;
import com.miraclesoft.enterpriseknowledgecopilot.project.service.ProjectService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/projects")
@RequiredArgsConstructor
public class ProjectController {

	private final ProjectService projectService;

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ProjectResponse createProject(@Valid @RequestBody CreateProjectRequest request,
			@AuthenticationPrincipal Jwt jwt) {

		return projectService.createProject(request, getUserId(jwt));
	}

	@GetMapping
	public List<ProjectResponse> getProjects(@AuthenticationPrincipal Jwt jwt) {

		return projectService.getAccessibleProjects(getUserId(jwt));
	}

	@GetMapping("/{projectId}")
	public ProjectResponse getProject(@PathVariable UUID projectId, @AuthenticationPrincipal Jwt jwt) {

		return projectService.getProject(projectId, getUserId(jwt));
	}

	@PostMapping("/{projectId}/members")
	@ResponseStatus(HttpStatus.CREATED)
	public ProjectMemberResponse addMember(@PathVariable UUID projectId,
			@Valid @RequestBody AddProjectMemberRequest request, @AuthenticationPrincipal Jwt jwt) {

		return projectService.addMember(projectId, request, getUserId(jwt));
	}

	@GetMapping("/{projectId}/members")
	public List<ProjectMemberResponse> getMembers(@PathVariable UUID projectId, @AuthenticationPrincipal Jwt jwt) {

		return projectService.getMembers(projectId, getUserId(jwt));
	}

	@PatchMapping("/{projectId}/members/{membershipId}")
	public ProjectMemberResponse updateMembership(@PathVariable UUID projectId, @PathVariable UUID membershipId,
			@Valid @RequestBody UpdateMembershipRequest request, @AuthenticationPrincipal Jwt jwt) {

		return projectService.updateMembership(projectId, membershipId, request, getUserId(jwt));
	}

	private UUID getUserId(Jwt jwt) {
		return UUID.fromString(jwt.getClaimAsString("userId"));
	}
}
