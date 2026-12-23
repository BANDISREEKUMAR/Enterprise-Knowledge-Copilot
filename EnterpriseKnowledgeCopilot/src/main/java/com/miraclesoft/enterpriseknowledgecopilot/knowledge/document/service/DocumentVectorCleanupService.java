package com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.service;

import java.util.UUID;

import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentVectorCleanupService {

	private final VectorStore vectorStore;

	public void deleteByDocumentId(UUID documentId) {

		if (documentId == null) {
			return;
		}

		String filterExpression = "documentId == '" + documentId + "'";

		vectorStore.delete(filterExpression);

		log.info("Deleted vector embeddings for document ID: {}", documentId);
	}
}
