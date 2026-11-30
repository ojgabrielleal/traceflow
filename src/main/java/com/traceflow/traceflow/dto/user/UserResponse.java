package com.traceflow.traceflow.dto.user;

import java.time.Instant;
import java.util.UUID;

import com.traceflow.traceflow.entity.UserStatus;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Representação pública de usuário retornada pela API.
 */
@Schema(description = "Representação pública de usuário retornada pela API")
public record UserResponse(
	@Schema(description = "Identificador único (UUID) do usuário", example = "550e8400-e29b-41d4-a716-446655440000")
	UUID uuid,
	@Schema(description = "Endereço de e-mail do usuário", example = "joao.silva@traceflow.com")
	String email,
	@Schema(description = "Primeiro nome do usuário", example = "João")
	String firstName,
	@Schema(description = "Sobrenome do usuário", example = "Silva")
	String lastName,
	@Schema(description = "Status cadastral do usuário", example = "ACTIVE")
	UserStatus status,
	@Schema(description = "Data e hora de criação do registro (UTC)", example = "2026-11-30T12:00:00Z")
	Instant createdAt,
	@Schema(description = "Data e hora da última atualização do registro (UTC)", example = "2026-11-30T12:30:00Z")
	Instant updatedAt
) {}
