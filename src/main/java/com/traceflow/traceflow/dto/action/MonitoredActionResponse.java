package com.traceflow.traceflow.dto.action;

import java.time.Instant;
import java.util.UUID;

/**
 * Resposta completa de uma ação monitorada para o painel.
 */
public record MonitoredActionResponse(
	UUID uuid,
	UUID apiKeyId,
	String name,
	String triggerType,
	String selector,
	String urlPattern,
	boolean active,
	Instant createdAt,
	Instant updatedAt
) {}
