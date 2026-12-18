package com.traceflow.traceflow.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.traceflow.traceflow.entity.User;

/**
 * Repositório Spring Data JPA para a entidade {@link User}.
 */
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
	Optional<User> findByUuid(UUID uuid);

	boolean existsByEmail(String email);

	Optional<User> findByEmail(String email);
}
