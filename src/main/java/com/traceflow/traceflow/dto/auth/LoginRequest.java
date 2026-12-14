package com.traceflow.traceflow.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Payload de entrada para autenticação de usuário.
 */
@Schema(description = "Credenciais para autenticação via login")
public record LoginRequest(
	@Schema(description = "E-mail do usuário", example = "maria@traceflow.com")
	String email,

	@Schema(description = "Senha do usuário", example = "SenhaForte@123")
	String password
) {}
