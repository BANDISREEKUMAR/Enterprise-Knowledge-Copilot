package com.miraclesoft.enterpriseknowledgecopilot.project.entity;

import java.time.Instant;
import java.util.UUID;

import com.miraclesoft.enterpriseknowledgecopilot.common.entity.AuditableEntity;
import com.miraclesoft.enterpriseknowledgecopilot.user.entity.AppUser;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "project_memberships", uniqueConstraints = @UniqueConstraint(name = "uq_project_member", columnNames = {
		"project_id", "user_id" }))
public class ProjectMembership extends AuditableEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "project_id", nullable = false)
	private Project project;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private AppUser user;

	@Column(name = "project_role", nullable = false, length = 30)
	private String projectRole = "MEMBER";

	@Column(name = "membership_status", nullable = false, length = 30)
	private String membershipStatus = "ACTIVE";

	@Column(name = "joined_at", nullable = false, updatable = false)
	private Instant joinedAt = Instant.now();
}
