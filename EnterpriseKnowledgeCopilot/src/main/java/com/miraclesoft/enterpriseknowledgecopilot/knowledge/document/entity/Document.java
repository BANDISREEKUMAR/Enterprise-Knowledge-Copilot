package com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.entity;

import java.util.UUID;

import com.miraclesoft.enterpriseknowledgecopilot.common.entity.AuditableEntity;
import com.miraclesoft.enterpriseknowledgecopilot.project.entity.Project;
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
@Table(name = "documents")
public class Document extends AuditableEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "project_id", nullable = false)
	private Project project;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "uploaded_by", nullable = false)
	private AppUser uploadedBy;

	@Column(nullable = false, length = 255)
	private String title;

	@Column(columnDefinition = "TEXT")
	private String description;

	@Column(name = "document_type", length = 50)
	private String documentType;

	@Column(nullable = false, length = 30)
	private String status = "ACTIVE";
}
