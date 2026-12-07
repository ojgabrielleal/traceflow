package com.traceflow.traceflow.dto.visitordevice;

import java.util.Map;
import java.util.UUID;

/**
 * Dados de entrada para registro ou atualização de dispositivo visitante.
 */
public record VisitorDeviceRegisterRequest(
		String deviceToken,
		String fingerprintHash,
		UUID userId,
		String userAgent,
		String language,
		String timezone,
		String screenResolution,
		String lastIp,
		Map<String, Object> lastLocation
) {}
