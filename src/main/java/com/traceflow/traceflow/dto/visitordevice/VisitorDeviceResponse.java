package com.traceflow.traceflow.dto.visitordevice;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Dados de saída de um dispositivo visitante.
 */
public record VisitorDeviceResponse(
		UUID uuid,
		String deviceToken,
		String fingerprintHash,
		UUID userId,
		String userAgent,
		String language,
		String timezone,
		String screenResolution,
		String lastIp,
		Map<String, Object> lastLocation,
		Instant firstSeenAt,
		Instant lastSeenAt) {}
