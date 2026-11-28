package com.traceflow.traceflow.dto.user;

import com.traceflow.traceflow.entity.UserStatus;

/**
 * Payload de entrada unificado para criação e atualização de usuário.
 */
public record UserRequest(
	String email,
	String password,
	String firstName,
	String lastName,
	UserStatus status
) {
}
