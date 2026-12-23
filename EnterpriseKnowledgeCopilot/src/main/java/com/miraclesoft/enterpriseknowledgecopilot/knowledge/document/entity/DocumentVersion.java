package com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.entity;

import java.time.Instant;
import java.util.UUID;

import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.enums.EmbeddingStatus;
import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.enums.ExtractionStatus;
import com.miraclesoft.enterpriseknowledgecopilot.user.entity.AppUser;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "document_versions", uniqueConstraints = @UniqueConstraint(name = "uq_document_version", columnNames = {
		"document_id", "version_number" }))
public class DocumentVersion {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "document_id", nullable = false)
	private Document document;

	@Column(name = "version_number", nullable = false)
	private Integer versionNumber;

	@Column(name = "original_filename", nullable = false, length = 500)
	private String originalFilename;

	@Column(name = "storage_key", nullable = false, length = 1000)
	private String storageKey;

	@Column(name = "mime_type", length = 150)
	private String mimeType;

	@Column(name = "file_size", nullable = false)
	private Long fileSize;

	@Column(name = "checksum_sha256", length = 64)
	private String checksumSha256;

	@Column(name = "is_current", nullable = false)
	private boolean current = true;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "uploaded_by", nullable = false)
	private AppUser uploadedBy;

	@Enumerated(EnumType.STRING)
	@Column(name = "extraction_status", nullable = false, length = 30)
	private ExtractionStatus extractionStatus = ExtractionStatus.PENDING;

	@Column(name = "extracted_text", columnDefinition = "TEXT")
	private String extractedText;

	@Column(name = "extraction_error", columnDefinition = "TEXT")
	private String extractionError;

	@Column(name = "extracted_at")
	private Instant extractedAt;

	@Enumerated(EnumType.STRING)
	@Column(name = "embedding_status", nullable = false, length = 30)
	private EmbeddingStatus embeddingStatus = EmbeddingStatus.PENDING;

	@Column(name = "chunk_count", nullable = false)
	private Integer chunkCount = 0;

	@Column(name = "embedded_at")
	private Instant embeddedAt;

	@Column(name = "embedding_error", columnDefinition = "TEXT")
	private String embeddingError;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt = Instant.now();
}
