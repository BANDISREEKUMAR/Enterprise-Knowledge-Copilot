package com.miraclesoft.enterpriseknowledgecopilot.project.entity;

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
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "projects")
public class Project extends AuditableEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@Column(nullable = false, length = 150)
	private String name;

	@Column(name = "project_key", nullable = false, unique = true, length = 50)
	private String projectKey;

	@Column(columnDefinition = "TEXT")
	private String description;

	@Column(nullable = false, length = 30)
	private String status = "ACTIVE";

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "created_by", nullable = false)
	private AppUser createdBy;
}
