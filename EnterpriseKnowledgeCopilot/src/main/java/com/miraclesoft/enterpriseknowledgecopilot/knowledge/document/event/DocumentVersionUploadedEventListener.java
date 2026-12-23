package com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.event;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.service.DocumentProcessingService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DocumentVersionUploadedEventListener {

	private final DocumentProcessingService processingService;

	@Async("documentProcessingExecutor")
	@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
	public void handleDocumentVersionUploaded(DocumentVersionUploadedEvent event) {
		processingService.processDocumentVersion(event.documentVersionId());
	}
}
