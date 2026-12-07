package com.traceflow.traceflow.entity;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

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
 * Entidade JPA mapeada para a tabela {@code visitor_devices}.
 */
@Entity
@Table(name = "visitor_devices")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VisitorDevice {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "uuid", nullable = false, unique = true, updatable = false)
	private UUID uuid;

	@Column(name = "device_token", nullable = false, unique = true, length = 255)
	private String deviceToken;

	@Column(name = "fingerprint_hash", length = 64)
	private String fingerprintHash;

	@Column(name = "user_id")
	private UUID userId;

	@Column(name = "user_agent", columnDefinition = "text")
	private String userAgent;

	@Column(name = "language", length = 20)
	private String language;

	@Column(name = "timezone", length = 64)
	private String timezone;

	@Column(name = "screen_resolution", length = 20)
	private String screenResolution;

	@Column(name = "last_ip", length = 45)
	private String lastIp;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(name = "last_location", columnDefinition = "jsonb")
	private Map<String, Object> lastLocation;

	@Column(name = "first_seen_at", nullable = false, updatable = false)
	private Instant firstSeenAt;

	@Column(name = "last_seen_at", nullable = false)
	private Instant lastSeenAt;

	@PrePersist
	void onPrePersist() {
		Instant now = Instant.now();

		if (uuid == null) {
			uuid = UUID.randomUUID();
		}

		if (firstSeenAt == null) {
			firstSeenAt = now;
		}

		if (lastSeenAt == null) {
			lastSeenAt = now;
		}
	}

	@PreUpdate
	void onPreUpdate() {
		lastSeenAt = Instant.now();
	}
}
