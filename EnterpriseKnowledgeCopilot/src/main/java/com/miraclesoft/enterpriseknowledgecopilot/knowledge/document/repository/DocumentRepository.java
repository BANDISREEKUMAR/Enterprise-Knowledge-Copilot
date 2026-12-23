package com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.miraclesoft.enterpriseknowledgecopilot.knowledge.document.entity.Document;

public interface DocumentRepository extends JpaRepository<Document, UUID> {

	@Query("""
			SELECT d
			FROM Document d
			JOIN ProjectMembership pm
			    ON pm.project.id = d.project.id
			WHERE d.id = :documentId
			  AND pm.user.id = :userId
			  AND pm.membershipStatus = 'ACTIVE'
			  AND d.project.status = 'ACTIVE'
			  AND d.status = 'ACTIVE'
			""")
	Optional<Document> findAccessibleDocument(@Param("documentId") UUID documentId, @Param("userId") UUID userId);

	@Query("""
			SELECT d
			FROM Document d
			JOIN ProjectMembership pm
			    ON pm.project.id = d.project.id
			WHERE pm.user.id = :userId
			  AND pm.membershipStatus = 'ACTIVE'
			  AND d.project.status = 'ACTIVE'
			  AND d.status = 'ACTIVE'
			ORDER BY d.createdAt DESC
			""")
	List<Document> findAccessibleDocuments(@Param("userId") UUID userId);

	List<Document> findByProjectIdAndStatus(UUID projectId, String status);
}
