package com.traceflow.traceflow.dto;

/**
 * Payload de entrada para criação de usuário.
 */
public record CreateUserRequest(
	String email,
	String password,
	String firstName,
	String lastName
) {
}
