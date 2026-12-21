package com.traceflow.traceflow.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidade JPA mapeada para a tabela {@code monitored_actions}.
 */
@Entity
@Table(name = "monitored_actions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MonitoredAction {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "uuid", nullable = false, unique = true, updatable = false)
	private UUID uuid;

	@Column(name = "api_key_id", nullable = false)
	private UUID apiKeyId;

	@Column(name = "name", nullable = false, length = 120)
	private String name;

	@Column(name = "trigger_type", nullable = false, length = 30)
	private String triggerType;

	@Column(name = "selector", nullable = false, length = 500)
	private String selector;

	@Column(name = "url_pattern", length = 500)
	private String urlPattern;

	@Column(name = "active", nullable = false)
	private boolean active;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	@PrePersist
	void onPrePersist() {
		Instant now = Instant.now();

		if (uuid == null) {
			uuid = UUID.randomUUID();
		}

		if (triggerType == null || triggerType.isBlank()) {
			triggerType = "click";
		}

		if (createdAt == null) {
			createdAt = now;
		}

		if (updatedAt == null) {
			updatedAt = now;
		}
	}

	@PreUpdate
	void onPreUpdate() {
		updatedAt = Instant.now();
	}
}
