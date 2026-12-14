package com.traceflow.traceflow.service.validations;

import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import com.traceflow.traceflow.dto.user.UserRequest;
import com.traceflow.traceflow.exception.InvalidUserDataException;

/**
 * Componente responsável pelas validações de entrada e payload das operações de usuário.
 */
@Component
public class UserValidation {

	private static final int MAX_EMAIL_LENGTH = 255;
	private static final int MAX_PASSWORD_LENGTH = 255;
	private static final int MAX_NAME_LENGTH = 100;
	private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

	/**
	 * Valida o payload de criação de usuário.
	 */
	public void validateCreateRequest(UserRequest request) {
		if (request == null) {
			throw new InvalidUserDataException("Payload de criação é obrigatório");
		}

		validateCommonProfileFields(request.email(), request.firstName(), request.lastName());
		validateRequiredText(request.password(), "password", MAX_PASSWORD_LENGTH);
	}

	/**
	 * Valida o UUID e o payload de atualização de usuário.
	 */
	public void validateUpdateRequest(UUID uuid, UserRequest request) {
		validateUuid(uuid);

		if (request == null) {
			throw new InvalidUserDataException("Payload de atualização é obrigatório");
		}

		validateCommonProfileFields(request.email(), request.firstName(), request.lastName());

		if (request.status() == null) {
			throw new InvalidUserDataException("Campo 'status' é obrigatório");
		}
	}

	/**
	 * Valida se o UUID do usuário foi informado.
	 */
	public void validateUuid(UUID uuid) {
		if (uuid == null) {
			throw new InvalidUserDataException("UUID do usuário é obrigatório");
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
