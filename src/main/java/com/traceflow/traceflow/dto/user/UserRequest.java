package com.traceflow.traceflow.dto.user;

import com.traceflow.traceflow.entity.UserStatus;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Payload de entrada unificado para criação e atualização de usuário.
 */
@Schema(description = "Payload de entrada para criação e atualização de usuário")
public record UserRequest(
	@Schema(description = "Endereço de e-mail do usuário", example = "joao.silva@traceflow.com")
	String email,
	@Schema(description = "Senha de acesso do usuário", example = "S3nhaForte!2026")
	String password,
	@Schema(description = "Primeiro nome do usuário", example = "João")
	String firstName,
	@Schema(description = "Sobrenome do usuário", example = "Silva")
	String lastName,
	@Schema(description = "Status cadastral do usuário", example = "ACTIVE")
	UserStatus status
) {}
