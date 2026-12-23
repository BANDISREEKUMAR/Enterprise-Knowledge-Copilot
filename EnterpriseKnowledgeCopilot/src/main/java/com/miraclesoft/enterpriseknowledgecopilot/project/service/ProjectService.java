package com.miraclesoft.enterpriseknowledgecopilot.project.service;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.miraclesoft.enterpriseknowledgecopilot.project.dto.AddProjectMemberRequest;
import com.miraclesoft.enterpriseknowledgecopilot.project.dto.CreateProjectRequest;
import com.miraclesoft.enterpriseknowledgecopilot.project.dto.ProjectMemberResponse;
import com.miraclesoft.enterpriseknowledgecopilot.project.dto.ProjectResponse;
import com.miraclesoft.enterpriseknowledgecopilot.project.dto.UpdateMembershipRequest;
import com.miraclesoft.enterpriseknowledgecopilot.project.entity.Project;
import com.miraclesoft.enterpriseknowledgecopilot.project.entity.ProjectMembership;
import com.miraclesoft.enterpriseknowledgecopilot.project.repository.ProjectMembershipRepository;
import com.miraclesoft.enterpriseknowledgecopilot.project.repository.ProjectRepository;
import com.miraclesoft.enterpriseknowledgecopilot.security.authorization.ProjectAuthorizationService;
import com.miraclesoft.enterpriseknowledgecopilot.user.entity.AppUser;
import com.miraclesoft.enterpriseknowledgecopilot.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProjectService {

	private final ProjectRepository projectRepository;
	private final ProjectMembershipRepository membershipRepository;
	private final UserRepository userRepository;
	private final ProjectAuthorizationService authorizationService;

	private static final Set<String> PROJECT_ROLES = Set.of("OWNER", "ADMIN", "MEMBER", "VIEWER");

	@Transactional
	public ProjectResponse createProject(CreateProjectRequest request, UUID creatorId) {

		if (projectRepository.existsByProjectKey(request.projectKey())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Project key already exists");
		}

		AppUser creator = findUser(creatorId);

		Project project = new Project();
		project.setName(request.name());
		project.setProjectKey(request.projectKey().toUpperCase());
		project.setDescription(request.description());
		project.setStatus("ACTIVE");
		project.setCreatedBy(creator);

		Project savedProject = projectRepository.save(project);

		ProjectMembership owner = new ProjectMembership();
		owner.setProject(savedProject);
		owner.setUser(creator);
		owner.setProjectRole("OWNER");
		owner.setMembershipStatus("ACTIVE");

		membershipRepository.save(owner);

		return toProjectResponse(savedProject);
	}

	@Transactional(readOnly = true)
	public List<ProjectResponse> getAccessibleProjects(UUID userId) {

		if (authorizationService.isPlatformAdmin()) {
			return projectRepository.findByStatus("ACTIVE").stream().map(this::toProjectResponse).toList();
		}

		return membershipRepository.findByUserIdAndMembershipStatus(userId, "ACTIVE").stream()
				.map(ProjectMembership::getProject).filter(project -> "ACTIVE".equals(project.getStatus())).distinct()
				.map(this::toProjectResponse).toList();
	}

	@Transactional(readOnly = true)
	public ProjectResponse getProject(UUID projectId, UUID userId) {

		Project project = findProject(projectId);
		checkProjectAccess(projectId, userId);

		return toProjectResponse(project);
	}

	@Transactional
	public ProjectMemberResponse addMember(UUID projectId, AddProjectMemberRequest request, UUID actorId) {

		checkProjectManager(projectId, actorId);

		String role = request.projectRole().toUpperCase();

		if (!PROJECT_ROLES.contains(role)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid project role");
		}

		if ("OWNER".equals(role)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Use the ownership transfer operation to assign OWNER");
		}

		Project project = findProject(projectId);

		AppUser user = userRepository.findByEmail(request.email().toLowerCase().trim())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));

		if (!user.isActive()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Employee account is inactive");
		}

		ProjectMembership membership = membershipRepository.findByProjectIdAndUserId(projectId, user.getId())
				.orElseGet(ProjectMembership::new);

		membership.setProject(project);
		membership.setUser(user);
		membership.setProjectRole(role);
		membership.setMembershipStatus("ACTIVE");

		return toMemberResponse(membershipRepository.save(membership));
	}

	@Transactional(readOnly = true)
	public List<ProjectMemberResponse> getMembers(UUID projectId, UUID actorId) {

		checkProjectAccess(projectId, actorId);

		return membershipRepository.findByProjectIdAndMembershipStatus(projectId, "ACTIVE").stream()
				.map(this::toMemberResponse).toList();
	}

	@Transactional
	public ProjectMemberResponse updateMembership(UUID projectId, UUID membershipId, UpdateMembershipRequest request,
			UUID actorId) {

		checkProjectManager(projectId, actorId);

		ProjectMembership membership = membershipRepository.findById(membershipId)
				.filter(m -> m.getProject().getId().equals(projectId))
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project membership not found"));

		String role = request.projectRole().toUpperCase();
		String status = request.membershipStatus().toUpperCase();

		if (!PROJECT_ROLES.contains(role)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid project role");
		}

		if (!Set.of("ACTIVE", "INACTIVE").contains(status)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid membership status");
		}

		if ("OWNER".equals(role)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Use the ownership transfer operation to assign OWNER");
		}

		if ("OWNER".equals(membership.getProjectRole())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Project ownership cannot be changed using this operation");
		}

		membership.setProjectRole(role);
		membership.setMembershipStatus(status);

		return toMemberResponse(membershipRepository.save(membership));
	}

	private void checkProjectAccess(UUID projectId, UUID userId) {

		if (!authorizationService.canAccessProject(projectId, userId)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have access to this project");
		}
	}

	private void checkProjectManager(UUID projectId, UUID userId) {

		if (!authorizationService.canManageProject(projectId, userId)) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Project administrator permission required");
		}
	}

	private Project findProject(UUID projectId) {

		return projectRepository.findById(projectId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found"));
	}

	private AppUser findUser(UUID userId) {

		return userRepository.findById(userId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
	}

	private ProjectResponse toProjectResponse(Project project) {

		return new ProjectResponse(project.getId(), project.getName(), project.getProjectKey(),
				project.getDescription(), project.getStatus(), project.getCreatedBy().getId(), project.getCreatedAt());
	}

	private ProjectMemberResponse toMemberResponse(ProjectMembership membership) {

		return new ProjectMemberResponse(membership.getId(), membership.getUser().getId(),
				membership.getUser().getFullName(), membership.getUser().getEmail(), membership.getProjectRole(),
				membership.getMembershipStatus(), membership.getJoinedAt());
	}
}
