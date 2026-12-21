package com.traceflow.traceflow.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidade JPA mapeada para a tabela {@code api_keys}.
 */
@Entity
@Table(name = "api_keys")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiKey {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "uuid", nullable = false, unique = true, updatable = false)
	private UUID uuid;

	@Column(name = "name", nullable = false, length = 100)
	private String name;

	@Column(name = "key_prefix", nullable = false, length = 20)
	private String keyPrefix;

	@Column(name = "key_hash", nullable = false, unique = true, length = 64)
	private String keyHash;

	@Column(name = "user_id")
	private UUID userId;

	@Column(name = "active", nullable = false)
	private boolean active;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@Column(name = "revoked_at")
	private Instant revokedAt;

	@PrePersist
	void onPrePersist() {
		if (uuid == null) {
			uuid = UUID.randomUUID();
		}

		if (createdAt == null) {
			createdAt = Instant.now();
		}
	}
}
