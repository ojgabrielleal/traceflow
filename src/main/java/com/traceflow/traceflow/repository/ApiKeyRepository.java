package com.traceflow.traceflow.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.traceflow.traceflow.entity.ApiKey;

/**
 * Repositório Spring Data JPA para a entidade {@link ApiKey}.
 */
public interface ApiKeyRepository extends JpaRepository<ApiKey, Long> {

	Optional<ApiKey> findByUuid(UUID uuid);

	Optional<ApiKey> findByKeyHashAndActiveTrue(String keyHash);

	List<ApiKey> findAllByOrderByCreatedAtDesc();
}
