package com.traceflow.traceflow.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Payload para alteração de senha de usuário autenticado.
 */
@Schema(description = "Payload para alteração de senha do usuário")
public record ChangePasswordRequest(
	@Schema(description = "Senha atual do usuário", requiredMode = Schema.RequiredMode.REQUIRED)
	String currentPassword,
	@Schema(description = "Nova senha desejada (mínimo 8 caracteres)", requiredMode = Schema.RequiredMode.REQUIRED)
	String newPassword
) {}
