package com.traceflow.traceflow.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Payload para redefinição de senha usando token temporário.
 */
@Schema(description = "Payload para redefinição de senha com token temporário")
public record ResetPasswordRequest(
	@Schema(description = "Token temporário de recuperação de senha", requiredMode = Schema.RequiredMode.REQUIRED)
	String token,
	@Schema(description = "Nova senha desejada (mínimo 8 caracteres)", requiredMode = Schema.RequiredMode.REQUIRED)
	String newPassword
) {}
