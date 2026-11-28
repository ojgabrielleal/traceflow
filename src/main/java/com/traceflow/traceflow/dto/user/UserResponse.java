package com.traceflow.traceflow.dto.user;

import java.time.Instant;
import java.util.UUID;

import com.traceflow.traceflow.entity.User;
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
) {

	/**
	 * Converte uma entidade {@link User} para {@link UserResponse}.
	 */
	public static UserResponse fromEntity(User user) {
		return new UserResponse(
			user.getUuid(),
			user.getEmail(),
			user.getFirstName(),
			user.getLastName(),
			user.getStatus(),
			user.getCreatedAt(),
			user.getUpdatedAt()
		);
	}
}
