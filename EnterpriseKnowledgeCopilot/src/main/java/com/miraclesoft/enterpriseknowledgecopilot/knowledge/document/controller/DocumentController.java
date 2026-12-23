package com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.controller;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.dto.DocumentEmbeddingResponse;
import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.dto.DocumentExtractionResponse;
import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.dto.DocumentResponse;
import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.dto.DocumentVersionResponse;
import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.service.DocumentService;
import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.service.DocumentService.DownloadDocument;

import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/documents")
@RequiredArgsConstructor
public class DocumentController {

	private final DocumentService documentService;

	@PostMapping(value = "/projects/{projectId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<DocumentResponse> uploadDocument(@PathVariable UUID projectId,
			@RequestParam @NotBlank String title, @RequestParam(required = false) String description,
			@RequestParam("file") MultipartFile file,
			@AuthenticationPrincipal org.springframework.security.oauth2.jwt.Jwt jwt) throws IOException {

		DocumentResponse response = documentService.uploadDocument(projectId, title, description, file, getUserId(jwt));

		return ResponseEntity.status(201).body(response);
	}

	@GetMapping("/projects/{projectId}")
	public ResponseEntity<List<DocumentResponse>> getProjectDocuments(@PathVariable UUID projectId,
			@AuthenticationPrincipal org.springframework.security.oauth2.jwt.Jwt jwt) {

		return ResponseEntity.ok(documentService.getProjectDocuments(projectId, getUserId(jwt)));
	}

	@GetMapping("/{documentId}")
	public ResponseEntity<DocumentResponse> getDocument(@PathVariable UUID documentId,
			@AuthenticationPrincipal org.springframework.security.oauth2.jwt.Jwt jwt) {

		return ResponseEntity.ok(documentService.getDocument(documentId, getUserId(jwt)));
	}

	@PostMapping(value = "/{documentId}/versions", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<DocumentVersionResponse> uploadNewVersion(@PathVariable UUID documentId,
			@RequestParam("file") MultipartFile file,
			@AuthenticationPrincipal org.springframework.security.oauth2.jwt.Jwt jwt) throws IOException {

		DocumentVersionResponse response = documentService.uploadNewVersion(documentId, file, getUserId(jwt));

		return ResponseEntity.status(201).body(response);
	}

	@GetMapping("/{documentId}/versions")
	public ResponseEntity<List<DocumentVersionResponse>> getVersions(@PathVariable UUID documentId,
			@AuthenticationPrincipal org.springframework.security.oauth2.jwt.Jwt jwt) {

		return ResponseEntity.ok(documentService.getDocumentVersions(documentId, getUserId(jwt)));
	}

	@GetMapping("/{documentId}/versions/{versionNumber}/extraction")
	public ResponseEntity<DocumentExtractionResponse> getExtractionStatus(@PathVariable UUID documentId,
			@PathVariable Integer versionNumber,
			@AuthenticationPrincipal org.springframework.security.oauth2.jwt.Jwt jwt) {

		return ResponseEntity.ok(documentService.getExtractionStatus(documentId, versionNumber, getUserId(jwt)));
	}

	@GetMapping(value = "/{documentId}/versions/{versionNumber}/extracted-text", produces = MediaType.TEXT_PLAIN_VALUE)
	public ResponseEntity<String> getExtractedText(@PathVariable UUID documentId, @PathVariable Integer versionNumber,
			@AuthenticationPrincipal org.springframework.security.oauth2.jwt.Jwt jwt) {

		return ResponseEntity.ok(documentService.getExtractedText(documentId, versionNumber, getUserId(jwt)));
	}

	@GetMapping("/{documentId}/versions/{versionNumber}/embedding")
	public ResponseEntity<DocumentEmbeddingResponse> getEmbeddingStatus(@PathVariable UUID documentId,
			@PathVariable Integer versionNumber,
			@AuthenticationPrincipal org.springframework.security.oauth2.jwt.Jwt jwt) {

		return ResponseEntity.ok(documentService.getEmbeddingStatus(documentId, versionNumber, getUserId(jwt)));
	}

	@PostMapping("/{documentId}/versions/{versionNumber}/embedding/reprocess")
	public ResponseEntity<Void> reprocessEmbeddings(@PathVariable UUID documentId, @PathVariable Integer versionNumber,
			@AuthenticationPrincipal org.springframework.security.oauth2.jwt.Jwt jwt) {

		documentService.reprocessEmbeddings(documentId, versionNumber, getUserId(jwt));

		return ResponseEntity.accepted().build();
	}

	@GetMapping("/{documentId}/download")
	public ResponseEntity<Resource> downloadCurrentVersion(@PathVariable UUID documentId,
			@AuthenticationPrincipal org.springframework.security.oauth2.jwt.Jwt jwt) {

		return buildDownloadResponse(documentService.downloadCurrentVersion(documentId, getUserId(jwt)));
	}

	@GetMapping("/{documentId}/versions/{versionNumber}/download")
	public ResponseEntity<Resource> downloadSpecificVersion(@PathVariable UUID documentId,
			@PathVariable Integer versionNumber,
			@AuthenticationPrincipal org.springframework.security.oauth2.jwt.Jwt jwt) {

		return buildDownloadResponse(
				documentService.downloadSpecificVersion(documentId, versionNumber, getUserId(jwt)));
	}

	@DeleteMapping("/{documentId}")
	public ResponseEntity<Void> deleteDocument(@PathVariable UUID documentId,
			@AuthenticationPrincipal org.springframework.security.oauth2.jwt.Jwt jwt) {

		documentService.deleteDocument(documentId, getUserId(jwt));

		return ResponseEntity.noContent().build();
	}

	private ResponseEntity<Resource> buildDownloadResponse(DownloadDocument download) {

		MediaType mediaType;

		try {
			mediaType = MediaType.parseMediaType(download.mimeType());
		} catch (Exception exception) {
			mediaType = MediaType.APPLICATION_OCTET_STREAM;
		}

		ContentDisposition disposition = ContentDisposition.attachment()
				.filename(download.filename(), StandardCharsets.UTF_8).build();

		return ResponseEntity.ok().contentType(mediaType)
				.header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString()).body(download.resource());
	}

	private UUID getUserId(org.springframework.security.oauth2.jwt.Jwt jwt) {

		if (jwt == null || jwt.getClaimAsString("userId") == null) {
			throw new IllegalStateException("Authenticated user ID is missing from JWT.");
		}

		return UUID.fromString(jwt.getClaimAsString("userId"));
	}
}
