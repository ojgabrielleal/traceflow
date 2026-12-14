package com.traceflow.traceflow.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Resposta de autenticação contendo os tokens JWT emitidos.
 */
@Schema(description = "Tokens JWT retornados após login ou renovação")
public record AuthTokenResponse(
	@Schema(description = "Access token JWT de curta duração")
	String accessToken,

	@Schema(description = "Refresh token JWT de longa duração")
	String refreshToken,

	@Schema(description = "Tipo do token para uso no header Authorization", example = "Bearer")
	String tokenType
) {}
