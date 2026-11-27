package com.traceflow.traceflow.entity;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class UserTest {

	@Test
	void shouldGenerateUuidBeforePersistWhenNull() {
		User user = User.builder()
			.email("alice@traceflow.com")
			.password("hashed-password")
			.firstName("Alice")
			.lastName("Silva")
			.build();

		assertThat(user.getUuid()).isNull();

		user.prePersist();

		assertThat(user.getUuid()).isNotNull();
	}

	@Test
	void shouldGenerateDistinctUuidsForDifferentUsers() {
		User first = User.builder()
			.email("first@traceflow.com")
			.password("hashed-password")
			.firstName("First")
			.lastName("User")
			.build();

		User second = User.builder()
			.email("second@traceflow.com")
			.password("hashed-password")
			.firstName("Second")
			.lastName("User")
			.build();

		first.prePersist();
		second.prePersist();

		assertThat(first.getUuid()).isNotNull();
		assertThat(second.getUuid()).isNotNull().isNotEqualTo(first.getUuid());
	}

	@Test
	void shouldPreserveExistingUuidOnPrePersist() {
		UUID explicitUuid = UUID.randomUUID();
		User user = User.builder()
			.uuid(explicitUuid)
			.email("explicit@traceflow.com")
			.password("hashed-password")
			.firstName("Explicit")
			.lastName("Uuid")
			.build();

		user.prePersist();

		assertThat(user.getUuid()).isEqualTo(explicitUuid);
	}

	@Test
	void shouldPopulateDefaultStatusAndTimestampsOnPrePersist() {
		User user = User.builder()
			.email("defaults@traceflow.com")
			.password("hashed-password")
			.firstName("Default")
			.lastName("Fields")
			.build();

		user.prePersist();

		assertThat(user.getStatus()).isEqualTo(UserStatus.ACTIVE);
		assertThat(user.getCreatedAt()).isNotNull();
		assertThat(user.getUpdatedAt()).isNotNull().isEqualTo(user.getCreatedAt());
	}

	@Test
	void shouldPreserveExplicitStatusOnPrePersist() {
		User user = User.builder()
			.email("inactive@traceflow.com")
			.password("hashed-password")
			.firstName("Bob")
			.lastName("Souza")
			.status(UserStatus.INACTIVE)
			.build();

		user.prePersist();

		assertThat(user.getStatus()).isEqualTo(UserStatus.INACTIVE);
	}

	@Test
	void shouldUpdateUpdatedAtOnPreUpdateWithoutChangingUuidOrCreatedAt() {
		UUID fixedUuid = UUID.randomUUID();
		Instant past = Instant.now().minusSeconds(60);
		User user = User.builder()
			.uuid(fixedUuid)
			.email("update@traceflow.com")
			.password("hashed-password")
			.firstName("Alice")
			.lastName("Silva")
			.status(UserStatus.ACTIVE)
			.createdAt(past)
			.updatedAt(past)
			.build();

		user.preUpdate();

		assertThat(user.getUpdatedAt()).isAfter(past);
		assertThat(user.getCreatedAt()).isEqualTo(past);
		assertThat(user.getUuid()).isEqualTo(fixedUuid);
	}

	@Test
	void shouldExcludePasswordFromToString() {
		User user = User.builder()
			.email("alice@traceflow.com")
			.password("super-secret-hash")
			.firstName("Alice")
			.lastName("Silva")
			.build();

		String representation = user.toString();

		assertThat(representation).contains("alice@traceflow.com");
		assertThat(representation).doesNotContain("super-secret-hash");
	}
}
