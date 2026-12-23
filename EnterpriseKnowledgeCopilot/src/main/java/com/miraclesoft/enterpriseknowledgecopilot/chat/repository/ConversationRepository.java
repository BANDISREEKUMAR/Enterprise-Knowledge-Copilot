package com.miraclesoft.enterpriseknowledgecopilot.chat.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.miraclesoft.enterpriseknowledgecopilot.chat.entity.Conversation;

public interface ConversationRepository extends JpaRepository<Conversation, UUID> {

	List<Conversation> findByUserIdAndStatusOrderByUpdatedAtDesc(UUID userId, String status);

	Optional<Conversation> findByIdAndUserId(UUID conversationId, UUID userId);

	List<Conversation> findByUserIdAndProjectId(UUID userId, UUID projectId);
}
