package com.traceflow.traceflow.mapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.traceflow.traceflow.dto.user.UserRequest;
import com.traceflow.traceflow.dto.user.UserResponse;
import com.traceflow.traceflow.entity.User;
import com.traceflow.traceflow.entity.UserStatus;
import com.traceflow.traceflow.exception.InvalidUserDataException;
import com.traceflow.traceflow.factory.UserFactory;

class UserMapperTest {

	private final UserMapper userMapper = new UserMapper();

	@Test
	void toEntityShouldCreateNewUserWithActiveStatus() {
		UserRequest request = UserFactory.userRequest(
			"alice@traceflow.com",
			"strong-pass",
			"Alice",
			"Silva",
			UserStatus.INACTIVE
		);

		User user = userMapper.toEntity(request);

		assertThat(user).isNotNull();
		assertThat(user.getEmail()).isEqualTo("alice@traceflow.com");
		assertThat(user.getPassword()).isEqualTo("strong-pass");
		assertThat(user.getFirstName()).isEqualTo("Alice");
		assertThat(user.getLastName()).isEqualTo("Silva");
		assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);
	}

	@Test
	void toEntityWithExistingUserShouldUpdateAllowedFieldsAndPreserveImmutableOnes() {
		UUID uuid = UUID.randomUUID();
		Instant createdAt = Instant.parse("2026-01-01T10:00:00Z");
		Instant updatedAt = Instant.parse("2026-01-02T10:00:00Z");

		User existing = User.builder()
			.id(10L)
			.uuid(uuid)
			.email("old@traceflow.com")
			.password("original-password")
			.firstName("Old")
			.lastName("Name")
			.status(UserStatus.ACTIVE)
			.createdAt(createdAt)
			.updatedAt(updatedAt)
			.build();

		UserRequest request = UserFactory.userRequest(
			"new@traceflow.com",
			"ignored-password",
			"New",
			"Surname",
			UserStatus.INACTIVE
		);

		User updated = userMapper.toEntity(request, existing);

		assertThat(updated).isSameAs(existing);
		assertThat(updated.getId()).isEqualTo(10L);
		assertThat(updated.getUuid()).isEqualTo(uuid);
		assertThat(updated.getPassword()).isEqualTo("original-password");
		assertThat(updated.getCreatedAt()).isEqualTo(createdAt);
		assertThat(updated.getUpdatedAt()).isEqualTo(updatedAt);
		assertThat(updated.getEmail()).isEqualTo("new@traceflow.com");
		assertThat(updated.getFirstName()).isEqualTo("New");
		assertThat(updated.getLastName()).isEqualTo("Surname");
		assertThat(updated.getStatus()).isEqualTo(UserStatus.INACTIVE);
	}

	@Test
	void toResponseShouldMapEntityFieldsToUserResponse() {
		UUID uuid = UUID.randomUUID();
		Instant createdAt = Instant.parse("2026-01-01T10:00:00Z");
		Instant updatedAt = Instant.parse("2026-01-02T10:00:00Z");

		User user = User.builder()
			.id(1L)
			.uuid(uuid)
			.email("bruno@traceflow.com")
			.password("secret")
			.firstName("Bruno")
			.lastName("Costa")
			.status(UserStatus.ACTIVE)
			.createdAt(createdAt)
			.updatedAt(updatedAt)
			.build();

		UserResponse response = userMapper.toResponse(user);

		assertThat(response).isNotNull();
		assertThat(response.uuid()).isEqualTo(uuid);
		assertThat(response.email()).isEqualTo("bruno@traceflow.com");
		assertThat(response.firstName()).isEqualTo("Bruno");
		assertThat(response.lastName()).isEqualTo("Costa");
		assertThat(response.status()).isEqualTo(UserStatus.ACTIVE);
		assertThat(response.createdAt()).isEqualTo(createdAt);
		assertThat(response.updatedAt()).isEqualTo(updatedAt);
	}

	@Test
	void toEntityShouldThrowInvalidUserDataExceptionWhenRequestIsNull() {
		assertThatThrownBy(() -> userMapper.toEntity(null))
			.isInstanceOf(InvalidUserDataException.class);
	}

	@Test
	void toEntityWithExistingUserShouldThrowInvalidUserDataExceptionWhenRequestOrExistingIsNull() {
		User existing = new User();
		UserRequest request = UserFactory.userRequest();

		assertThatThrownBy(() -> userMapper.toEntity(null, existing))
			.isInstanceOf(InvalidUserDataException.class);

		assertThatThrownBy(() -> userMapper.toEntity(request, null))
			.isInstanceOf(InvalidUserDataException.class);
	}

	@Test
	void toResponseShouldThrowInvalidUserDataExceptionWhenUserIsNull() {
		assertThatThrownBy(() -> userMapper.toResponse(null))
			.isInstanceOf(InvalidUserDataException.class);
	}
}
