package com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.dto;

import java.time.Instant;
import java.util.UUID;

public record DocumentVersionResponse(

		UUID id,

		UUID documentId,

		Integer versionNumber,

		String originalFilename,

		String mimeType,

		Long fileSize,

		String checksumSha256,

		boolean current,

		UUID uploadedBy,

		String extractionStatus,

		Instant extractedAt,

		String embeddingStatus,

		Integer chunkCount,

		Instant embeddedAt,

		String embeddingError,

		Instant createdAt

) {
}
