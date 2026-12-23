package com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.service;

import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.dto.DocumentEmbeddingResponse;
import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.dto.DocumentExtractionResponse;
import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.dto.DocumentResponse;
import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.dto.DocumentVersionResponse;
import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.entity.Document;
import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.entity.DocumentVersion;
import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.enums.EmbeddingStatus;
import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.enums.ExtractionStatus;
import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.event.DocumentTextExtractedEvent;
import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.event.DocumentVersionUploadedEvent;
import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.repository.DocumentRepository;
import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.repository.DocumentVersionRepository;
import com.miraclesoft.enterpriseknowledgecopilot.project.entity.Project;
import com.miraclesoft.enterpriseknowledgecopilot.project.repository.ProjectRepository;
import com.miraclesoft.enterpriseknowledgecopilot.security.authorization.ProjectAuthorizationService;
import com.miraclesoft.enterpriseknowledgecopilot.user.entity.AppUser;
import com.miraclesoft.enterpriseknowledgecopilot.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DocumentService {

	private final DocumentRepository documentRepository;

	private final DocumentVersionRepository versionRepository;

	private final ProjectRepository projectRepository;

	private final UserRepository userRepository;

	private final ProjectAuthorizationService authorizationService;

	private final FileStorageService fileStorageService;

	private final DocumentVectorCleanupService vectorCleanupService;

	private final DocumentEmbeddingPersistenceService embeddingPersistenceService;

	private final ApplicationEventPublisher eventPublisher;

	private static final long MAX_FILE_SIZE = 25L * 1024 * 1024;

	private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "docx", "xlsx", "txt", "csv", "json", "png",
			"jpg", "jpeg");

	@Transactional
	public DocumentResponse uploadDocument(UUID projectId, String title, String description, MultipartFile file,
			UUID userId) throws IOException {

		validateFile(file);
		validateTitle(title);

		if (!authorizationService.canUploadDocuments(projectId, userId)) {
			throw new AccessDeniedException("You do not have permission to upload documents.");
		}

		Project project = findProject(projectId);

		if (!"ACTIVE".equals(project.getStatus())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Cannot upload documents to an inactive project.");
		}

		AppUser user = findUser(userId);

		Document document = new Document();

		document.setProject(project);
		document.setUploadedBy(user);
		document.setTitle(title.trim());
		document.setDescription(description);
		document.setDocumentType(getExtension(file.getOriginalFilename()));
		document.setStatus("ACTIVE");

		document = documentRepository.saveAndFlush(document);

		createVersion(document, file, user, 1);

		return toDocumentResponse(document);
	}

	@Transactional
	public DocumentVersionResponse uploadNewVersion(UUID documentId, MultipartFile file, UUID userId)
			throws IOException {

		validateFile(file);

		Document document = getAccessibleDocument(documentId, userId);

		UUID projectId = document.getProject().getId();

		if (!authorizationService.canUploadDocuments(projectId, userId)) {
			throw new AccessDeniedException("You do not have permission to upload document versions.");
		}

		AppUser user = findUser(userId);

		int nextVersion = versionRepository.findTopByDocumentIdOrderByVersionNumberDesc(documentId)
				.map(version -> version.getVersionNumber() + 1).orElse(1);

		/*
		 * Mark the old current version as non-current before creating the new current
		 * version.
		 */
		DocumentVersion oldVersion = versionRepository.findByDocumentIdAndCurrentTrue(documentId).orElse(null);

		if (oldVersion != null) {

			oldVersion.setCurrent(false);

			oldVersion.setEmbeddingStatus(EmbeddingStatus.SUPERSEDED);
			oldVersion.setChunkCount(0);
			oldVersion.setEmbeddedAt(null);
			oldVersion.setEmbeddingError(null);

			versionRepository.saveAndFlush(oldVersion);
		}

		DocumentVersion newVersion = createVersion(document, file, user, nextVersion);

		/*
		 * Previous version embeddings are no longer valid for current-version
		 * retrieval.
		 */
		vectorCleanupService.deleteByDocumentId(documentId);

		return toVersionResponse(newVersion);
	}

	@Transactional(readOnly = true)
	public List<DocumentResponse> getProjectDocuments(UUID projectId, UUID userId) {

		checkProjectAccess(projectId, userId);

		return documentRepository.findByProjectIdAndStatus(projectId, "ACTIVE").stream().map(this::toDocumentResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	public DocumentResponse getDocument(UUID documentId, UUID userId) {

		return toDocumentResponse(getAccessibleDocument(documentId, userId));
	}

	@Transactional(readOnly = true)
	public List<DocumentVersionResponse> getDocumentVersions(UUID documentId, UUID userId) {

		getAccessibleDocument(documentId, userId);

		return versionRepository.findByDocumentIdOrderByVersionNumberDesc(documentId).stream()
				.map(this::toVersionResponse).toList();
	}

	@Transactional(readOnly = true)
	public DocumentExtractionResponse getExtractionStatus(UUID documentId, Integer versionNumber, UUID userId) {

		getAccessibleDocument(documentId, userId);

		DocumentVersion version = findVersion(documentId, versionNumber);

		String extractedText = version.getExtractedText();

		return new DocumentExtractionResponse(version.getId(), version.getVersionNumber(),
				version.getExtractionStatus().name(), extractedText == null ? 0 : extractedText.length(),
				version.getExtractedAt(), version.getExtractionError());
	}

	@Transactional(readOnly = true)
	public String getExtractedText(UUID documentId, Integer versionNumber, UUID userId) {

		getAccessibleDocument(documentId, userId);

		DocumentVersion version = findVersion(documentId, versionNumber);

		if (version.getExtractionStatus() != ExtractionStatus.COMPLETED) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"Extracted text is not available. Current status: " + version.getExtractionStatus());
		}

		return version.getExtractedText();
	}

	@Transactional(readOnly = true)
	public DocumentEmbeddingResponse getEmbeddingStatus(UUID documentId, Integer versionNumber, UUID userId) {

		getAccessibleDocument(documentId, userId);

		DocumentVersion version = findVersion(documentId, versionNumber);

		return new DocumentEmbeddingResponse(version.getId(), version.getVersionNumber(),
				version.getEmbeddingStatus().name(), version.getChunkCount(), version.getEmbeddedAt(),
				version.getEmbeddingError());
	}

	@Transactional
	public void reprocessEmbeddings(UUID documentId, Integer versionNumber, UUID userId) {

		Document document = getAccessibleDocument(documentId, userId);

		if (!authorizationService.canUploadDocuments(document.getProject().getId(), userId)) {

			throw new AccessDeniedException("You do not have permission to reprocess document embeddings.");
		}

		DocumentVersion version = findVersion(documentId, versionNumber);

		if (!version.isCurrent()) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"Only the current document version can be reprocessed.");
		}

		if (version.getExtractionStatus() != ExtractionStatus.COMPLETED) {
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"Document extraction must be completed before reprocessing.");
		}

		embeddingPersistenceService.resetForReprocessing(version.getId());

		eventPublisher.publishEvent(new DocumentTextExtractedEvent(version.getId()));
	}

	@Transactional(readOnly = true)
	public DownloadDocument downloadCurrentVersion(UUID documentId, UUID userId) {

		getAccessibleDocument(documentId, userId);

		DocumentVersion version = versionRepository.findByDocumentIdAndCurrentTrue(documentId).orElseThrow(
				() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Current document version not found."));

		return createDownload(version);
	}

	@Transactional(readOnly = true)
	public DownloadDocument downloadSpecificVersion(UUID documentId, Integer versionNumber, UUID userId) {

		getAccessibleDocument(documentId, userId);

		DocumentVersion version = findVersion(documentId, versionNumber);

		return createDownload(version);
	}

	@Transactional
	public void deleteDocument(UUID documentId, UUID userId) {

		Document document = getAccessibleDocument(documentId, userId);

		if (!authorizationService.canManageProject(document.getProject().getId(), userId)) {

			throw new AccessDeniedException(
					"Only project owners, admins or platform administrators can delete documents.");
		}

		document.setStatus("DELETED");

		documentRepository.save(document);

		vectorCleanupService.deleteByDocumentId(documentId);
	}

	private DocumentVersion createVersion(Document document, MultipartFile file, AppUser user, int versionNumber)
			throws IOException {

		String storageKey = fileStorageService.store(file, document.getProject().getId(), document.getId());

		try {

			DocumentVersion version = new DocumentVersion();

			version.setDocument(document);
			version.setUploadedBy(user);
			version.setVersionNumber(versionNumber);
			version.setOriginalFilename(sanitizeFilename(file.getOriginalFilename()));
			version.setStorageKey(storageKey);
			version.setMimeType(resolveMimeType(file));
			version.setFileSize(file.getSize());
			version.setChecksumSha256(calculateChecksum(file));
			version.setCurrent(true);
			version.setExtractionStatus(ExtractionStatus.PENDING);
			version.setEmbeddingStatus(EmbeddingStatus.PENDING);
			version.setChunkCount(0);

			DocumentVersion savedVersion = versionRepository.saveAndFlush(version);

			eventPublisher.publishEvent(new DocumentVersionUploadedEvent(savedVersion.getId()));

			return savedVersion;

		} catch (Exception exception) {

			try {
				fileStorageService.delete(storageKey);
			} catch (Exception cleanupException) {
				exception.addSuppressed(cleanupException);
			}

			throw exception;
		}
	}

	private Document getAccessibleDocument(UUID documentId, UUID userId) {

		Document document = documentRepository.findById(documentId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found."));

		checkProjectAccess(document.getProject().getId(), userId);

		if (!"ACTIVE".equals(document.getStatus())) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found.");
		}

		return document;
	}

	private void checkProjectAccess(UUID projectId, UUID userId) {

		if (!authorizationService.canAccessProject(projectId, userId)) {
			throw new AccessDeniedException("You do not have access to this project.");
		}

		Project project = findProject(projectId);

		if (!"ACTIVE".equals(project.getStatus())) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found.");
		}
	}

	private Project findProject(UUID projectId) {

		return projectRepository.findById(projectId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Project not found."));
	}

	private AppUser findUser(UUID userId) {

		return userRepository.findById(userId).filter(AppUser::isActive)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Active employee not found."));
	}

	private DocumentVersion findVersion(UUID documentId, Integer versionNumber) {

		return versionRepository.findByDocumentIdAndVersionNumber(documentId, versionNumber)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document version not found."));
	}

	private void validateFile(MultipartFile file) {

		if (file == null || file.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please select a file.");
		}

		if (file.getSize() > MAX_FILE_SIZE) {
			throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "File size must not exceed 25 MB.");
		}

		String extension = getExtension(file.getOriginalFilename());

		if (!ALLOWED_EXTENSIONS.contains(extension)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported file type: " + extension);
		}

		String mimeType = resolveMimeType(file);

		Set<String> allowedMimeTypes = Set.of("application/pdf",
				"application/vnd.openxmlformats-officedocument.wordprocessingml.document",
				"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", "text/plain", "text/csv",
				"application/csv", "application/json", "text/json", "image/png", "image/jpeg",
				"application/octet-stream");

		if (!allowedMimeTypes.contains(mimeType)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported MIME type: " + mimeType);
		}
	}

	private void validateTitle(String title) {

		if (title == null || title.isBlank() || title.length() > 255) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Title is required and must not exceed 255 characters.");
		}
	}

	private String getExtension(String filename) {

		if (filename == null || filename.isBlank() || !filename.contains(".")) {

			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File must have a valid extension.");
		}

		return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
	}

	private String sanitizeFilename(String filename) {

		if (filename == null || filename.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Original filename is required.");
		}

		String sanitized = filename.replace("\\", "/");

		sanitized = sanitized.substring(sanitized.lastIndexOf('/') + 1);

		if (sanitized.length() > 500) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Filename is too long.");
		}

		return sanitized;
	}

	private String resolveMimeType(MultipartFile file) {

		String contentType = file.getContentType();

		if (contentType == null || contentType.isBlank()) {
			return "application/octet-stream";
		}

		return contentType.toLowerCase();
	}

	private String calculateChecksum(MultipartFile file) throws IOException {

		try {

			MessageDigest digest = MessageDigest.getInstance("SHA-256");

			try (InputStream inputStream = file.getInputStream()) {

				byte[] buffer = new byte[8192];

				int bytesRead;

				while ((bytesRead = inputStream.read(buffer)) != -1) {
					digest.update(buffer, 0, bytesRead);
				}
			}

			return HexFormat.of().formatHex(digest.digest());

		} catch (NoSuchAlgorithmException exception) {

			throw new IllegalStateException("SHA-256 algorithm is unavailable.", exception);
		}
	}

	private DownloadDocument createDownload(DocumentVersion version) {

		Resource resource = fileStorageService.load(version.getStorageKey());

		return new DownloadDocument(resource, version.getOriginalFilename(), version.getMimeType());
	}

	private DocumentResponse toDocumentResponse(Document document) {

		return new DocumentResponse(document.getId(), document.getProject().getId(), document.getTitle(),
				document.getDescription(), document.getDocumentType(), document.getStatus(),
				document.getUploadedBy().getId());
	}

	private DocumentVersionResponse toVersionResponse(DocumentVersion version) {

		return new DocumentVersionResponse(version.getId(), version.getDocument().getId(), version.getVersionNumber(),
				version.getOriginalFilename(), version.getMimeType(), version.getFileSize(),
				version.getChecksumSha256(), version.isCurrent(), version.getUploadedBy().getId(),
				version.getExtractionStatus().name(), version.getExtractedAt(), version.getEmbeddingStatus().name(),
				version.getChunkCount(), version.getEmbeddedAt(), version.getEmbeddingError(), version.getCreatedAt());
	}

	public record DownloadDocument(Resource resource, String filename, String mimeType) {
	}
}
