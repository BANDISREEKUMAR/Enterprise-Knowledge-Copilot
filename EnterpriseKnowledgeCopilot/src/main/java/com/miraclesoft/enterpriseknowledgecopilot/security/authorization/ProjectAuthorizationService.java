package com.miraclesoft.enterpriseknowledgecopilot.security.authorization;

import java.util.Set;
import java.util.UUID;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.miraclesoft.enterpriseknowledgecopilot.project.entity.ProjectMembership;
import com.miraclesoft.enterpriseknowledgecopilot.project.repository.ProjectMembershipRepository;

import lombok.RequiredArgsConstructor;
//This checks whether an employee has active membership and the required project role.

@Service
@RequiredArgsConstructor
public class ProjectAuthorizationService {

	private final ProjectMembershipRepository membershipRepository;

	private static final Set<String> MANAGER_ROLES = Set.of("OWNER", "ADMIN");

	private static final Set<String> DOCUMENT_UPLOAD_ROLES = Set.of("OWNER", "ADMIN", "MEMBER");

	@Transactional(readOnly = true)
	public boolean hasActiveMembership(UUID projectId, UUID userId) {

		return membershipRepository.findByProjectIdAndUserId(projectId, userId)
				.filter(m -> "ACTIVE".equals(m.getMembershipStatus())).isPresent();
	}

	@Transactional(readOnly = true)
	public boolean hasProjectRole(UUID projectId, UUID userId, String requiredRole) {

		return membershipRepository.findByProjectIdAndUserId(projectId, userId)
				.filter(m -> "ACTIVE".equals(m.getMembershipStatus())).map(ProjectMembership::getProjectRole)
				.map(requiredRole::equals).orElse(false);
	}

	@Transactional(readOnly = true)
	public boolean canAccessProject(UUID projectId, UUID userId) {

		if (isPlatformAdmin()) {
			return true;
		}

		return hasActiveMembership(projectId, userId);
	}

	@Transactional(readOnly = true)
	public boolean canManageProject(UUID projectId, UUID userId) {

		if (isPlatformAdmin()) {
			return true;
		}

		return membershipRepository.findByProjectIdAndUserId(projectId, userId)
				.filter(m -> "ACTIVE".equals(m.getMembershipStatus())).map(ProjectMembership::getProjectRole)
				.map(MANAGER_ROLES::contains).orElse(false);
	}

	@Transactional(readOnly = true)
	public boolean canUploadDocuments(UUID projectId, UUID userId) {

		if (isPlatformAdmin()) {
			return true;
		}

		return membershipRepository.findByProjectIdAndUserId(projectId, userId)
				.filter(m -> "ACTIVE".equals(m.getMembershipStatus())).map(ProjectMembership::getProjectRole)
				.map(DOCUMENT_UPLOAD_ROLES::contains).orElse(false);
	}

	public boolean isPlatformAdmin() {

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

		if (authentication == null || !authentication.isAuthenticated()) {
			return false;
		}

		return authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority)
				.anyMatch("ROLE_PLATFORM_ADMIN"::equals);
	}
}
