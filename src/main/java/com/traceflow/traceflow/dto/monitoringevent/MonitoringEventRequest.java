package com.traceflow.traceflow.dto.monitoringevent;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Dados de entrada para registro de um evento de monitoramento.
 */
public record MonitoringEventRequest(
	UUID visitorDeviceId,
	String sessionId,
	String eventType,
	String pageUrl,
	String referrer,
	String ipAddress,
	Map<String, Object> location,
	Map<String, Object> requestData,
	Instant occurredAt
) {}
