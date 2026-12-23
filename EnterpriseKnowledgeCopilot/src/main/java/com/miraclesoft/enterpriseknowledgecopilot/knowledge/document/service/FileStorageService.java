package com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.service;

import java.io.IOException;
import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {

	String store(MultipartFile file, UUID projectId, UUID documentId) throws IOException;

	Resource load(String storageKey);

	void delete(String storageKey);
}
