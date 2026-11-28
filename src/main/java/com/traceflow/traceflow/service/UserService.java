package com.traceflow.traceflow.service;

import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.traceflow.traceflow.dto.CreateUserRequest;
import com.traceflow.traceflow.dto.UpdateUserRequest;
import com.traceflow.traceflow.dto.UserResponse;
import com.traceflow.traceflow.entity.User;
import com.traceflow.traceflow.entity.UserStatus;
import com.traceflow.traceflow.exception.DuplicateEmailException;
import com.traceflow.traceflow.exception.InvalidUserDataException;
import com.traceflow.traceflow.exception.UserNotFoundException;
import com.traceflow.traceflow.repository.UserRepository;

import lombok.RequiredArgsConstructor;

/**
 * Camada de serviço responsável pelas operações CRUD de usuários.
 */
@Service
@RequiredArgsConstructor
public class UserService {

	private static final int MAX_EMAIL_LENGTH = 255;
	private static final int MAX_PASSWORD_LENGTH = 255;
	private static final int MAX_NAME_LENGTH = 100;
	private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

	private final UserRepository userRepository;

	/**
	 * Lista todos os usuários cadastrados sem expor dados sensíveis.
	 */
	public List<UserResponse> index() {
		return userRepository.findAll().stream()
			.map(UserResponse::fromEntity)
			.toList();
	}

	/**
	 * Cria um novo usuário com status inicial {@link UserStatus#ACTIVE}.
	 */
	public UserResponse store(CreateUserRequest request) {
		validateCreateRequest(request);
		if (userRepository.existsByEmail(request.email())) {
			throw new DuplicateEmailException(request.email());
		}

		User user = User.builder()
			.email(request.email())
			.password(request.password())
			.firstName(request.firstName())
			.lastName(request.lastName())
			.status(UserStatus.ACTIVE)
			.build();

		return UserResponse.fromEntity(userRepository.save(user));
	}

	/**
	 * Atualiza os dados permitidos de um usuário identificado por {@code uuid}.
	 */
	public UserResponse update(UUID uuid, UpdateUserRequest request) {
		validateUpdateRequest(uuid, request);

		User existing = findUserOrThrow(uuid);
		userRepository.findByEmail(request.email())
			.filter(found -> !found.getUuid().equals(uuid))
			.ifPresent(found -> {
				throw new DuplicateEmailException(request.email());
			});

		existing.setEmail(request.email());
		existing.setFirstName(request.firstName());
		existing.setLastName(request.lastName());
		existing.setStatus(request.status());

		return UserResponse.fromEntity(userRepository.save(existing));
	}

	/**
	 * Realiza a exclusão lógica de um usuário alterando seu status para {@link UserStatus#INACTIVE}.
	 */
	public void delete(UUID uuid) {
		User existing = findUserOrThrow(uuid);
		existing.setStatus(UserStatus.INACTIVE);
		userRepository.save(existing);
	}

	private User findUserOrThrow(UUID uuid) {
		if (uuid == null) {
			throw new InvalidUserDataException("UUID do usuário é obrigatório");
		}
		return userRepository.findByUuid(uuid)
			.orElseThrow(() -> new UserNotFoundException(uuid));
	}

	private void validateCreateRequest(CreateUserRequest request) {
		if (request == null) {
			throw new InvalidUserDataException("Payload de criação é obrigatório");
		}
		validateCommonProfileFields(request.email(), request.firstName(), request.lastName());
		validateRequiredText(request.password(), "password", MAX_PASSWORD_LENGTH);
	}

	private void validateUpdateRequest(UUID uuid, UpdateUserRequest request) {
		if (uuid == null) {
			throw new InvalidUserDataException("UUID do usuário é obrigatório");
		}
		if (request == null) {
			throw new InvalidUserDataException("Payload de atualização é obrigatório");
		}
		validateCommonProfileFields(request.email(), request.firstName(), request.lastName());
		if (request.status() == null) {
			throw new InvalidUserDataException("Campo 'status' é obrigatório");
		}
	}

	private void validateCommonProfileFields(String email, String firstName, String lastName) {
		validateRequiredText(email, "email", MAX_EMAIL_LENGTH);
		if (!EMAIL_PATTERN.matcher(email).matches()) {
			throw new InvalidUserDataException("Campo 'email' possui formato inválido");
		}
		validateRequiredText(firstName, "firstName", MAX_NAME_LENGTH);
		validateRequiredText(lastName, "lastName", MAX_NAME_LENGTH);
	}

	private void validateRequiredText(String value, String fieldName, int maxLength) {
		if (value == null || value.isBlank()) {
			throw new InvalidUserDataException("Campo '" + fieldName + "' é obrigatório");
		}
		if (value.length() > maxLength) {
			throw new InvalidUserDataException(
				"Campo '" + fieldName + "' excede o limite de " + maxLength + " caracteres"
			);
		}
	}
}
