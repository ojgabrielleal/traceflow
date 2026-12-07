package com.traceflow.traceflow.dto.monitoringevent;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Dados de saída de um evento de monitoramento.
 */
public record MonitoringEventResponse(
	UUID uuid,
	UUID visitorDeviceId,
	String sessionId,
	String eventType,
	String pageUrl,
	String referrer,
	String ipAddress,
	Map<String, Object> location,
	Map<String, Object> requestData,
	Instant occurredAt,
	Instant createdAt
) {}
