package com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.entity.DocumentVersion;
import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.enums.ExtractionStatus;
import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.event.DocumentTextExtractedEvent;
import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.repository.DocumentVersionRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DocumentExtractionPersistenceService {

	private final DocumentVersionRepository versionRepository;

	private final ApplicationEventPublisher eventPublisher;

	@Transactional
	public ProcessingData markProcessing(UUID versionId) {

		DocumentVersion version = findVersion(versionId);

		if (version.getExtractionStatus() == ExtractionStatus.COMPLETED
				|| version.getExtractionStatus() == ExtractionStatus.PROCESSING) {

			return null;
		}

		version.setExtractionStatus(ExtractionStatus.PROCESSING);
		version.setExtractionError(null);
		version.setExtractedAt(null);

		versionRepository.save(version);

		return new ProcessingData(version.getStorageKey(), version.getOriginalFilename());
	}

	@Transactional
	public void markCompleted(UUID versionId, String extractedText) {

		DocumentVersion version = findVersion(versionId);

		version.setExtractedText(extractedText);
		version.setExtractionStatus(ExtractionStatus.COMPLETED);
		version.setExtractionError(null);
		version.setExtractedAt(Instant.now());

		versionRepository.save(version);

		eventPublisher.publishEvent(new DocumentTextExtractedEvent(versionId));
	}

	@Transactional
	public void markFailed(UUID versionId, String errorMessage) {

		DocumentVersion version = findVersion(versionId);

		version.setExtractionStatus(ExtractionStatus.FAILED);
		version.setExtractionError(truncate(errorMessage, 2000));
		version.setExtractedAt(null);

		versionRepository.save(version);
	}

	private DocumentVersion findVersion(UUID versionId) {

		return versionRepository.findById(versionId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document version not found."));
	}

	private String truncate(String value, int maxLength) {

		if (value == null || value.isBlank()) {
			return "Document extraction failed.";
		}

		return value.length() > maxLength ? value.substring(0, maxLength) : value;
	}

	public record ProcessingData(String storageKey, String originalFilename) {
	}
}
