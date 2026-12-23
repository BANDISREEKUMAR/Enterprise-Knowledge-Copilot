package com.miraclesoft.enterpriseknowledgecopilot.user.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.miraclesoft.enterpriseknowledgecopilot.user.entity.AppRole;

public interface RoleRepository extends JpaRepository<AppRole, UUID> {

	Optional<AppRole> findByName(String name);
}
