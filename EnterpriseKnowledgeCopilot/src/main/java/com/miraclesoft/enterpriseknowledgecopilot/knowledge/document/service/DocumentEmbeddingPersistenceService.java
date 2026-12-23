package com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.entity.DocumentVersion;
import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.enums.EmbeddingStatus;
import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.enums.ExtractionStatus;
import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.repository.DocumentVersionRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DocumentEmbeddingPersistenceService {

	private final DocumentVersionRepository versionRepository;

	@Transactional
	public ProcessingData markProcessing(UUID versionId) {

		DocumentVersion version = findVersion(versionId);

		if (!version.isCurrent()) {

			markSuperseded(version);

			return null;
		}

		if (version.getExtractionStatus() != ExtractionStatus.COMPLETED) {
			throw new IllegalStateException("Document extraction must be completed before embedding.");
		}

		if (version.getEmbeddingStatus() == EmbeddingStatus.COMPLETED
				|| version.getEmbeddingStatus() == EmbeddingStatus.PROCESSING
				|| version.getEmbeddingStatus() == EmbeddingStatus.SUPERSEDED) {

			return null;
		}

		version.setEmbeddingStatus(EmbeddingStatus.PROCESSING);
		version.setEmbeddingError(null);
		version.setEmbeddedAt(null);
		version.setChunkCount(0);

		versionRepository.save(version);

		return new ProcessingData(version.getId(), version.getDocument().getId(),
				version.getDocument().getProject().getId(), version.getDocument().getTitle(),
				version.getVersionNumber(), version.getOriginalFilename(), version.getExtractedText());
	}

	@Transactional
	public void markCompleted(UUID versionId, int chunkCount) {

		DocumentVersion version = findVersion(versionId);

		if (!version.isCurrent()) {
			markSuperseded(version);
			return;
		}

		version.setEmbeddingStatus(EmbeddingStatus.COMPLETED);
		version.setChunkCount(chunkCount);
		version.setEmbeddedAt(Instant.now());
		version.setEmbeddingError(null);

		versionRepository.save(version);
	}

	@Transactional
	public void markFailed(UUID versionId, String errorMessage) {

		DocumentVersion version = findVersion(versionId);

		if (!version.isCurrent()) {
			markSuperseded(version);
			return;
		}

		version.setEmbeddingStatus(EmbeddingStatus.FAILED);
		version.setChunkCount(0);
		version.setEmbeddedAt(null);
		version.setEmbeddingError(truncate(errorMessage, 2000));

		versionRepository.save(version);
	}

	@Transactional
	public void markSuperseded(UUID versionId) {

		DocumentVersion version = findVersion(versionId);

		markSuperseded(version);
	}

	@Transactional(readOnly = true)
	public boolean isCurrentVersion(UUID versionId) {

		return versionRepository.findById(versionId).map(DocumentVersion::isCurrent).orElse(false);
	}

	@Transactional
	public void resetForReprocessing(UUID versionId) {

		DocumentVersion version = findVersion(versionId);

		if (!version.isCurrent()) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"Only the current document version can be reprocessed.");
		}

		if (version.getExtractionStatus() != ExtractionStatus.COMPLETED) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"Document extraction must be completed before reprocessing.");
		}

		version.setEmbeddingStatus(EmbeddingStatus.PENDING);
		version.setEmbeddingError(null);
		version.setEmbeddedAt(null);
		version.setChunkCount(0);

		versionRepository.save(version);
	}

	private void markSuperseded(DocumentVersion version) {

		version.setEmbeddingStatus(EmbeddingStatus.SUPERSEDED);
		version.setEmbeddingError(null);
		version.setEmbeddedAt(null);
		version.setChunkCount(0);

		versionRepository.save(version);
	}

	private DocumentVersion findVersion(UUID versionId) {

		return versionRepository.findById(versionId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document version not found."));
	}

	private String truncate(String value, int maxLength) {

		if (value == null || value.isBlank()) {
			return "Document embedding generation failed.";
		}

		return value.length() > maxLength ? value.substring(0, maxLength) : value;
	}

	public record ProcessingData(UUID versionId, UUID documentId, UUID projectId, String documentTitle,
			Integer versionNumber, String originalFilename, String extractedText) {
	}
}
