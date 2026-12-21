package com.traceflow.traceflow.dto.action;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Payload para criação de uma ação monitorada pelo painel.
 */
public record CreateMonitoredActionRequest(
	@NotNull UUID apiKeyId,
	@NotBlank @Size(max = 120) String name,
	@NotBlank @Size(max = 30) String triggerType,
	@NotBlank @Size(max = 500) String selector,
	@Size(max = 500) String urlPattern,
	Boolean active
) {}
