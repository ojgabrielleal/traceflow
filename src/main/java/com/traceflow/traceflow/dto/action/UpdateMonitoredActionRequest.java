package com.traceflow.traceflow.dto.action;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Payload para atualização de uma ação monitorada existente.
 */
public record UpdateMonitoredActionRequest(
	@NotBlank @Size(max = 120) String name,
	@NotBlank @Size(max = 30) String triggerType,
	@NotBlank @Size(max = 500) String selector,
	@Size(max = 500) String urlPattern,
	Boolean active
) {}
