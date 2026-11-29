package com.traceflow.traceflow.dto.user;

import java.time.Instant;
import java.util.UUID;

import com.traceflow.traceflow.entity.UserStatus;

/**
 * Representação pública de usuário retornada pela API.
 */
public record UserResponse(
	UUID uuid,
	String email,
	String firstName,
	String lastName,
	UserStatus status,
	Instant createdAt,
	Instant updatedAt
) {}
