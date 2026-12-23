package com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.entity.DocumentVersion;

public interface DocumentVersionRepository extends JpaRepository<DocumentVersion, UUID> {

	List<DocumentVersion> findByDocumentIdOrderByVersionNumberDesc(UUID documentId);

	Optional<DocumentVersion> findByDocumentIdAndCurrentTrue(UUID documentId);

	Optional<DocumentVersion> findByDocumentIdAndVersionNumber(UUID documentId, Integer versionNumber);

	Optional<DocumentVersion> findTopByDocumentIdOrderByVersionNumberDesc(UUID documentId);
}
