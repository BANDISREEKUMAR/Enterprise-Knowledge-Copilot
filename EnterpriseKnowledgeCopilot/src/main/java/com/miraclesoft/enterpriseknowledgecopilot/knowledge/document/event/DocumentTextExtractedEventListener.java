package com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.event;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.service.DocumentEmbeddingService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DocumentTextExtractedEventListener {

	private final DocumentEmbeddingService embeddingService;

	@Async("documentProcessingExecutor")
	@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
	public void handleDocumentTextExtracted(DocumentTextExtractedEvent event) {

		embeddingService.processDocumentVersion(event.documentVersionId());
	}
}
