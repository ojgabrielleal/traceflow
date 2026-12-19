package com.traceflow.traceflow.factory;

import java.time.Instant;
import java.util.UUID;

import com.traceflow.traceflow.dto.user.UserRequest;
import com.traceflow.traceflow.dto.user.UserResponse;
import com.traceflow.traceflow.entity.UserStatus;

/**
 * Factory utilitária para criação determinística de DTOs de teste do domínio {@code User}.
 */
public final class UserFactory {

	public static final UUID DEFAULT_UUID = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");
	public static final String DEFAULT_EMAIL = "joao.silva@traceflow.com";
	public static final String DEFAULT_PASSWORD = "S3nhaForte!2026";
	public static final String DEFAULT_FIRST_NAME = "João";
	public static final String DEFAULT_LAST_NAME = "Silva";
	public static final UserStatus DEFAULT_STATUS = UserStatus.ACTIVE;
	public static final Instant DEFAULT_CREATED_AT = Instant.parse("2026-11-30T12:00:00Z");
	public static final Instant DEFAULT_UPDATED_AT = Instant.parse("2026-11-30T12:30:00Z");

	private UserFactory() {}

	public static UserRequest userRequest() {
		return new UserRequest(
			DEFAULT_EMAIL,
			DEFAULT_PASSWORD,
			DEFAULT_FIRST_NAME,
			DEFAULT_LAST_NAME,
			DEFAULT_STATUS
		);
	}

	public static UserRequest userRequest(String email, String password, String firstName, String lastName, UserStatus status) {
		return new UserRequest(
			email,
			password,
			firstName,
			lastName,
			status
		);
	}

	public static UserResponse userResponse() {
		return userResponse(DEFAULT_UUID, DEFAULT_EMAIL, DEFAULT_FIRST_NAME, DEFAULT_LAST_NAME, DEFAULT_STATUS);
	}

	public static UserResponse userResponse(UUID uuid, String email, String firstName, String lastName, UserStatus status) {
		return new UserResponse(
			uuid,
			email,
			firstName,
			lastName,
			status,
			DEFAULT_CREATED_AT,
			DEFAULT_UPDATED_AT
		);
	}
}
