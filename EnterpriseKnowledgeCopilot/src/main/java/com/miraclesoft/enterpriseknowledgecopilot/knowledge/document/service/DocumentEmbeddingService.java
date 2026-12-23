package com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.service;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.service.DocumentEmbeddingPersistenceService.ProcessingData;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentEmbeddingService {

	private final DocumentEmbeddingPersistenceService persistenceService;

	private final DocumentChunkingService chunkingService;

	private final DocumentVectorCleanupService cleanupService;

	private final VectorStore vectorStore;

	@Value("${app.document-chunking.embedding-batch-size:100}")
	private int embeddingBatchSize;

	public void processDocumentVersion(UUID versionId) {

		ProcessingData data = null;

		try {

			data = persistenceService.markProcessing(versionId);

			if (data == null) {
				return;
			}

			if (data.extractedText() == null || data.extractedText().isBlank()) {
				throw new IllegalStateException("Extracted document text is empty.");
			}

			List<String> chunks = chunkingService.chunk(data.extractedText());

			if (chunks.isEmpty()) {
				throw new IllegalStateException("No chunks were generated from the extracted text.");
			}

			if (!persistenceService.isCurrentVersion(versionId)) {

				persistenceService.markSuperseded(versionId);

				return;
			}

			/*
			 * Remove any existing embeddings for this document. This makes reprocessing
			 * idempotent and ensures that old document versions are not used by future
			 * retrieval.
			 */
			cleanupService.deleteByDocumentId(data.documentId());

			List<Document> vectorDocuments = createVectorDocuments(data, chunks);

			saveInBatches(vectorDocuments);

			if (!persistenceService.isCurrentVersion(versionId)) {

				cleanupService.deleteByDocumentId(data.documentId());

				persistenceService.markSuperseded(versionId);

				return;
			}

			persistenceService.markCompleted(versionId, chunks.size());

			log.info("Document embedding completed. Document ID: {}, Version ID: {}, Chunks: {}", data.documentId(),
					versionId, chunks.size());

		} catch (Exception exception) {

			log.error("Document embedding failed. Version ID: {}", versionId, exception);

			if (data != null) {

				try {
					cleanupService.deleteByDocumentId(data.documentId());
				} catch (Exception cleanupException) {
					exception.addSuppressed(cleanupException);
					log.error("Failed to clean up partial vector records for document {}", data.documentId(),
							cleanupException);
				}
			}

			try {
				persistenceService.markFailed(versionId, exception.getMessage());
			} catch (Exception persistenceException) {
				log.error("Unable to update embedding failure status. Version ID: {}", versionId, persistenceException);
			}
		}
	}

	private List<Document> createVectorDocuments(ProcessingData data, List<String> chunks) {

		List<Document> documents = new ArrayList<>();

		for (int index = 0; index < chunks.size(); index++) {

			String chunkText = chunks.get(index);

			String chunkId = UUID.nameUUIDFromBytes((data.versionId() + ":" + index).getBytes(StandardCharsets.UTF_8))
					.toString();

			Map<String, Object> metadata = new HashMap<>();

			metadata.put("documentId", data.documentId().toString());
			metadata.put("documentVersionId", data.versionId().toString());
			metadata.put("projectId", data.projectId().toString());
			metadata.put("documentTitle", data.documentTitle());
			metadata.put("versionNumber", data.versionNumber());
			metadata.put("chunkIndex", index);
			metadata.put("originalFilename", data.originalFilename());

			Document vectorDocument = new Document(chunkId, chunkText, metadata);

			documents.add(vectorDocument);
		}

		return documents;
	}

	private void saveInBatches(List<Document> documents) {

		if (embeddingBatchSize <= 0) {
			throw new IllegalStateException("Embedding batch size must be greater than zero.");
		}

		for (int start = 0; start < documents.size(); start += embeddingBatchSize) {

			int end = Math.min(start + embeddingBatchSize, documents.size());

			List<Document> batch = documents.subList(start, end);

			vectorStore.add(batch);

			log.debug("Saved vector batch. Start: {}, End: {}", start, end);
		}
	}
}
