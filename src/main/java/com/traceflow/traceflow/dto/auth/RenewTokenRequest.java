package com.traceflow.traceflow.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Payload de entrada para renovação de access token.
 */
@Schema(description = "Refresh token utilizado para gerar um novo access token")
public record RenewTokenRequest(
	@Schema(description = "Refresh token válido emitido no login")
	String refreshToken
) {}
