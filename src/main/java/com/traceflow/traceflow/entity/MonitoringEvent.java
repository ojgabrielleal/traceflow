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
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Entidade JPA mapeada para a tabela {@code monitoring_events}.
 */
@Entity
@Table(name = "monitoring_events")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MonitoringEvent {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "uuid", nullable = false, unique = true, updatable = false)
	private UUID uuid;

	@Column(name = "visitor_device_id", nullable = false)
	private UUID visitorDeviceId;

	@Column(name = "session_id", length = 255)
	private String sessionId;

	@Column(name = "event_type", nullable = false, length = 100)
	private String eventType;

	@Column(name = "page_url", columnDefinition = "text")
	private String pageUrl;

	@Column(name = "referrer", columnDefinition = "text")
	private String referrer;

	@Column(name = "ip_address", length = 45)
	private String ipAddress;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(name = "location", columnDefinition = "jsonb")
	private Map<String, Object> location;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(name = "request_data", columnDefinition = "jsonb")
	private Map<String, Object> requestData;

	@Column(name = "occurred_at")
	private Instant occurredAt;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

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
