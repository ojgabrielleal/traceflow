package com.traceflow.traceflow.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Payload de entrada para logout e revogação do refresh token.
 */
@Schema(description = "Refresh token a ser revogado no logout")
public record LogoutRequest(
	@Schema(description = "Refresh token a ser invalidado")
	String refreshToken
) {}
