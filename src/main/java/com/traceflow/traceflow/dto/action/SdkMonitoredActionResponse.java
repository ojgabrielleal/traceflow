package com.traceflow.traceflow.dto.action;

import java.util.UUID;

/**
 * Resposta enxuta de uma ação monitorada ativa para consumo pelo SDK no navegador.
 */
public record SdkMonitoredActionResponse(
	UUID uuid,
	String name,
	String triggerType,
	String selector,
	String urlPattern
) {}
