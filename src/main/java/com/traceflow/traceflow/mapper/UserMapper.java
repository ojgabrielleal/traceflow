package com.traceflow.traceflow.mapper;

import org.springframework.stereotype.Component;

import com.traceflow.traceflow.dto.user.UserRequest;
import com.traceflow.traceflow.dto.user.UserResponse;
import com.traceflow.traceflow.entity.User;
import com.traceflow.traceflow.entity.UserStatus;
import com.traceflow.traceflow.exception.InvalidUserDataException;

/**
 * Mapper responsável por centralizar as conversões entre {@link User} e seus DTOs.
 */
@Component
public class UserMapper {

	/**
	 * Constrói uma nova entidade {@link User} a partir de {@link UserRequest} com status {@link UserStatus#ACTIVE}.
	 */
	public User toEntity(UserRequest request) {
		if (request == null) {
			throw new InvalidUserDataException("Payload de usuário é obrigatório");
		}

		return User.builder()
			.email(request.email())
			.password(request.password())
			.firstName(request.firstName())
			.lastName(request.lastName())
			.status(UserStatus.ACTIVE)
			.build();
	}

	/**
	 * Atualiza os dados permitidos de uma entidade {@link User} existente a partir de {@link UserRequest}.
	 */
	public User toEntity(UserRequest request, User existing) {
		if (request == null) {
			throw new InvalidUserDataException("Payload de usuário é obrigatório");
		}

		if (existing == null) {
			throw new InvalidUserDataException("Entidade de usuário existente é obrigatória");
		}

		existing.setEmail(request.email());
		existing.setFirstName(request.firstName());
		existing.setLastName(request.lastName());
		existing.setStatus(request.status());

		return existing;
	}

	/**
	 * Converte uma entidade {@link User} para {@link UserResponse}.
	 */
	public UserResponse toResponse(User user) {
		if (user == null) {
			throw new InvalidUserDataException("Entidade de usuário é obrigatória");
		}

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
