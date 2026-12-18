package com.traceflow.traceflow.service.validations;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.traceflow.traceflow.dto.user.ChangePasswordRequest;
import com.traceflow.traceflow.dto.user.UserRequest;
import com.traceflow.traceflow.entity.UserStatus;
import com.traceflow.traceflow.exception.InvalidUserDataException;

class UserValidationTest {

	private final UserValidation userValidation = new UserValidation();

	@Test
	void validateCreateRequestShouldPassWhenAllFieldsAreValid() {
		UserRequest request = new UserRequest(
			"alice@traceflow.com",
			"strong-pass",
			"Alice",
			"Silva",
			null
		);

		assertThatCode(() -> userValidation.validateCreateRequest(request))
			.doesNotThrowAnyException();
	}

	@Test
	void validateCreateRequestShouldThrowWhenPayloadIsNull() {
		assertThatThrownBy(() -> userValidation.validateCreateRequest(null))
			.isInstanceOf(InvalidUserDataException.class)
			.hasMessage("Payload de criação é obrigatório");
	}

	@Test
	void validateCreateRequestShouldThrowWhenEmailIsBlankOrInvalid() {
		UserRequest blankEmail = new UserRequest("   ", "strong-pass", "Alice", "Silva", null);
		UserRequest invalidEmail = new UserRequest("invalid-email", "strong-pass", "Alice", "Silva", null);
		UserRequest oversizedEmail = new UserRequest("a".repeat(247) + "@test.com", "strong-pass", "Alice", "Silva", null);

		assertThatThrownBy(() -> userValidation.validateCreateRequest(blankEmail))
			.isInstanceOf(InvalidUserDataException.class)
			.hasMessage("Campo 'email' é obrigatório");

		assertThatThrownBy(() -> userValidation.validateCreateRequest(invalidEmail))
			.isInstanceOf(InvalidUserDataException.class)
			.hasMessage("Campo 'email' possui formato inválido");

		assertThatThrownBy(() -> userValidation.validateCreateRequest(oversizedEmail))
			.isInstanceOf(InvalidUserDataException.class)
			.hasMessage("Campo 'email' excede o limite de 255 caracteres");
	}

	@Test
	void validateCreateRequestShouldThrowWhenNameOrPasswordIsInvalid() {
		UserRequest blankFirstName = new UserRequest("alice@traceflow.com", "strong-pass", " ", "Silva", null);
		UserRequest oversizedLastName = new UserRequest("alice@traceflow.com", "strong-pass", "Alice", "S".repeat(101), null);
		UserRequest blankPassword = new UserRequest("alice@traceflow.com", "", "Alice", "Silva", null);
		UserRequest oversizedPassword = new UserRequest("alice@traceflow.com", "p".repeat(256), "Alice", "Silva", null);

		assertThatThrownBy(() -> userValidation.validateCreateRequest(blankFirstName))
			.isInstanceOf(InvalidUserDataException.class)
			.hasMessage("Campo 'firstName' é obrigatório");

		assertThatThrownBy(() -> userValidation.validateCreateRequest(oversizedLastName))
			.isInstanceOf(InvalidUserDataException.class)
			.hasMessage("Campo 'lastName' excede o limite de 100 caracteres");

		assertThatThrownBy(() -> userValidation.validateCreateRequest(blankPassword))
			.isInstanceOf(InvalidUserDataException.class)
			.hasMessage("Campo 'password' é obrigatório");

		assertThatThrownBy(() -> userValidation.validateCreateRequest(oversizedPassword))
			.isInstanceOf(InvalidUserDataException.class)
			.hasMessage("Campo 'password' excede o limite de 255 caracteres");
	}

	@Test
	void validateUpdateRequestShouldPassWhenAllFieldsAreValid() {
		UUID uuid = UUID.randomUUID();
		UserRequest request = new UserRequest(
			"alice@traceflow.com",
			null,
			"Alice",
			"Silva",
			UserStatus.ACTIVE
		);

		assertThatCode(() -> userValidation.validateUpdateRequest(uuid, request))
			.doesNotThrowAnyException();
	}

	@Test
	void validateUpdateRequestShouldThrowWhenUuidPayloadOrStatusIsMissing() {
		UUID uuid = UUID.randomUUID();
		UserRequest validRequest = new UserRequest("alice@traceflow.com", null, "Alice", "Silva", UserStatus.ACTIVE);
		UserRequest missingStatus = new UserRequest("alice@traceflow.com", null, "Alice", "Silva", null);

		assertThatThrownBy(() -> userValidation.validateUpdateRequest(null, validRequest))
			.isInstanceOf(InvalidUserDataException.class)
			.hasMessage("UUID do usuário é obrigatório");

		assertThatThrownBy(() -> userValidation.validateUpdateRequest(uuid, null))
			.isInstanceOf(InvalidUserDataException.class)
			.hasMessage("Payload de atualização é obrigatório");

		assertThatThrownBy(() -> userValidation.validateUpdateRequest(uuid, missingStatus))
			.isInstanceOf(InvalidUserDataException.class)
			.hasMessage("Campo 'status' é obrigatório");
	}

	@Test
	void validateUuidShouldValidateNonNullUuid() {
		UUID uuid = UUID.randomUUID();

		assertThatCode(() -> userValidation.validateUuid(uuid))
			.doesNotThrowAnyException();

		assertThatThrownBy(() -> userValidation.validateUuid(null))
			.isInstanceOf(InvalidUserDataException.class)
			.hasMessage("UUID do usuário é obrigatório");
	}

	@Test
	void validateChangePasswordRequestShouldPassWhenValidAndThrowWhenInvalid() {
		UUID uuid = UUID.randomUUID();
		ChangePasswordRequest validRequest = new ChangePasswordRequest("old-password", "new-strong-password");
		ChangePasswordRequest shortPassword = new ChangePasswordRequest("old-password", "1234567");
		ChangePasswordRequest samePassword = new ChangePasswordRequest("same-password", "same-password");

		assertThatCode(() -> userValidation.validateChangePasswordRequest(uuid, validRequest))
			.doesNotThrowAnyException();

		assertThatThrownBy(() -> userValidation.validateChangePasswordRequest(uuid, shortPassword))
			.isInstanceOf(InvalidUserDataException.class)
			.hasMessage("Campo 'newPassword' deve ter no mínimo 8 caracteres");

		assertThatThrownBy(() -> userValidation.validateChangePasswordRequest(uuid, samePassword))
			.isInstanceOf(InvalidUserDataException.class)
			.hasMessage("A nova senha deve ser diferente da senha atual");
	}
}
