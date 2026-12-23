package com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.dto;
import java.time.Instant;
import java.util.UUID;

public record DocumentEmbeddingResponse(

		UUID documentVersionId,

		Integer versionNumber,

		String embeddingStatus,

		Integer chunkCount,

		Instant embeddedAt,

		String embeddingError

) {
}
