package com.traceflow.traceflow.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Payload para solicitação de recuperação de senha.
 */
@Schema(description = "Payload para solicitação de recuperação de senha")
public record ForgotPasswordRequest(
	@Schema(description = "E-mail cadastrado do usuário", example = "alice@traceflow.com", requiredMode = Schema.RequiredMode.REQUIRED)
	String email
) {}
