package com.miraclesoft.enterpriseknowledgecopilot.project.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.miraclesoft.enterpriseknowledgecopilot.project.entity.ProjectMembership;

public interface ProjectMembershipRepository extends JpaRepository<ProjectMembership, UUID> {

	Optional<ProjectMembership> findByProjectIdAndUserId(UUID projectId, UUID userId);

	List<ProjectMembership> findByUserIdAndMembershipStatus(UUID userId, String membershipStatus);

	List<ProjectMembership> findByProjectIdAndMembershipStatus(UUID projectId, String membershipStatus);

	boolean existsByProjectIdAndUserIdAndMembershipStatus(UUID projectId, UUID userId, String membershipStatus);
}
