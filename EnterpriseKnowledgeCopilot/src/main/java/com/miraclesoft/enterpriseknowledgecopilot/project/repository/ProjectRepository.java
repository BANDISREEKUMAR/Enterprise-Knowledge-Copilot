package com.miraclesoft.enterpriseknowledgecopilot.project.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.miraclesoft.enterpriseknowledgecopilot.project.entity.Project;

public interface ProjectRepository extends JpaRepository<Project, UUID> {

	Optional<Project> findByProjectKey(String projectKey);

	boolean existsByProjectKey(String projectKey);

	List<Project> findByStatus(String status);
}
