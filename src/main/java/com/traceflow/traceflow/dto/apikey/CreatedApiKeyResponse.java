package com.traceflow.traceflow.dto.apikey;

import java.time.Instant;
import java.util.UUID;

/**
 * Resposta retornada uma única vez na criação de uma API Key, incluindo a chave completa.
 */
public record CreatedApiKeyResponse(
	UUID uuid,
	String name,
	String keyPrefix,
	String apiKey,
	boolean active,
	Instant createdAt
) {}
