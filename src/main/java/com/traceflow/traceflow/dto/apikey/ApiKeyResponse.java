package com.traceflow.traceflow.dto.apikey;

import java.time.Instant;
import java.util.UUID;

/**
 * Resposta de listagem de API Key (sem expor hash nem chave completa).
 */
public record ApiKeyResponse(
	UUID uuid,
	String name,
	String keyPrefix,
	boolean active,
	Instant createdAt,
	Instant revokedAt
) {}
