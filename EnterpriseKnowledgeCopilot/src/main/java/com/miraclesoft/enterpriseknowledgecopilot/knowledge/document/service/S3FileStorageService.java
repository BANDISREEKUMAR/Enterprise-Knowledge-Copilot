package com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.service;

import java.io.IOException;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.GetObjectResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

@Service
public class S3FileStorageService implements FileStorageService {

	private final S3Client s3Client;
	private final String bucketName;

	public S3FileStorageService(S3Client s3Client, @Value("${AWS_S3_BUCKET}") String bucketName) {

		this.s3Client = s3Client;
		this.bucketName = bucketName;
	}

	@Override
	public String store(MultipartFile file, UUID projectId, UUID documentId) throws IOException {

		String originalFilename = file.getOriginalFilename();

		String extension = "";

		if (originalFilename != null && originalFilename.contains(".")) {

			extension = originalFilename.substring(originalFilename.lastIndexOf(".")).toLowerCase();
		}

		String storageKey = "projects/" + projectId + "/documents/" + documentId + "/" + UUID.randomUUID() + extension;

		PutObjectRequest request = PutObjectRequest.builder().bucket(bucketName).key(storageKey)
				.contentType(file.getContentType() == null ? "application/octet-stream" : file.getContentType())
				.build();

		s3Client.putObject(request, RequestBody.fromInputStream(file.getInputStream(), file.getSize()));

		return storageKey;
	}

	@Override
	public Resource load(String storageKey) {

		GetObjectRequest request = GetObjectRequest.builder().bucket(bucketName).key(storageKey).build();

		ResponseInputStream<GetObjectResponse> response = s3Client.getObject(request);

		return new InputStreamResource(response);
	}

	@Override
	public void delete(String storageKey) {

		DeleteObjectRequest request = DeleteObjectRequest.builder().bucket(bucketName).key(storageKey).build();

		s3Client.deleteObject(request);
	}
}
