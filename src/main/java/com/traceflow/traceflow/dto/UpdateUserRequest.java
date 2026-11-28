package com.traceflow.traceflow.dto;

import com.traceflow.traceflow.entity.UserStatus;

/**
 * Payload de entrada para atualização de usuário.
 */
public record UpdateUserRequest(
	String email,
	String firstName,
	String lastName,
	UserStatus status
) {
}
