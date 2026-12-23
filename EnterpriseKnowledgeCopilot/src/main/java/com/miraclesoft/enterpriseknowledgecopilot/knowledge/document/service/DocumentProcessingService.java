package com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.service;

import java.io.InputStream;
import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.extraction.DocumentTextExtractionService;
import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.service.DocumentExtractionPersistenceService.ProcessingData;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentProcessingService {

	private final FileStorageService fileStorageService;

	private final DocumentTextExtractionService extractionService;

	private final DocumentExtractionPersistenceService persistenceService;

	public void processDocumentVersion(UUID versionId) {

		try {

			ProcessingData processingData = persistenceService.markProcessing(versionId);

			if (processingData == null) {
				return;
			}

			Resource resource = fileStorageService.load(processingData.storageKey());

			String extractedText;

			try (InputStream inputStream = resource.getInputStream()) {

				extractedText = extractionService.extract(processingData.originalFilename(), inputStream);
			}

			if (extractedText == null || extractedText.isBlank()) {

				throw new IllegalStateException("No readable text was found in the document.");
			}

			persistenceService.markCompleted(versionId, extractedText);

			log.info("Document extraction completed successfully. Version ID: {}", versionId);

		} catch (Exception exception) {

			log.error("Document extraction failed. Version ID: {}", versionId, exception);

			try {

				persistenceService.markFailed(versionId, exception.getMessage());

			} catch (Exception persistenceException) {

				log.error("Unable to update extraction failure status. Version ID: {}", versionId,
						persistenceException);
			}
		}
	}
}
