package com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.dto;

import java.time.Instant;
import java.util.UUID;

public record DocumentExtractionResponse(

		UUID documentVersionId,

		Integer versionNumber,

		String extractionStatus,

		Integer extractedCharacterCount,

		Instant extractedAt,

		String extractionError

) {
}
