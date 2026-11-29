package com.traceflow.traceflow.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.SQLException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceException;

@SpringBootTest
class UserPersistenceTest {

	@Autowired
	private EntityManager entityManager;

	@Autowired
	private Environment environment;

	@Autowired
	private PlatformTransactionManager transactionManager;

	@Test
	void shouldValidateUserEntitySchemaAgainstUsersTable() {
		assertThat(environment.getProperty("spring.jpa.hibernate.ddl-auto")).isEqualTo("validate");
		assertThat(entityManager.getMetamodel().entity(User.class)).isNotNull();
	}

	@Test
	void shouldGenerateUuidBeforeInsertAndPersistDefaults() {
		executeInRolledBackTransaction(() -> {
			User first = User.builder()
				.email("alice.entity@traceflow.com")
				.password("hashed-password-1")
				.firstName("Alice")
				.lastName("Silva")
				.build();

			assertThat(first.getUuid()).isNull();

			entityManager.persist(first);

			assertThat(first.getUuid()).isNotNull();
			assertThat(first.getId()).isNotNull().isPositive();
			UUID generatedUuid = first.getUuid();

			entityManager.flush();
			entityManager.clear();

			User reloaded = entityManager.find(User.class, first.getId());
			assertThat(reloaded).isNotNull();
			assertThat(reloaded.getUuid()).isEqualTo(generatedUuid);
			assertThat(reloaded.getStatus()).isEqualTo(UserStatus.ACTIVE);
			assertThat(reloaded.getCreatedAt()).isNotNull();
			assertThat(reloaded.getUpdatedAt()).isNotNull();

			User second = User.builder()
				.email("bob.entity@traceflow.com")
				.password("hashed-password-2")
				.firstName("Bob")
				.lastName("Souza")
				.build();

			entityManager.persist(second);
			entityManager.flush();

			assertThat(second.getId()).isGreaterThan(first.getId());
			assertThat(second.getUuid()).isNotNull().isNotEqualTo(generatedUuid);
		});
	}

	@Test
	void shouldPreserveExplicitUuidWhenPersisting() {
		executeInRolledBackTransaction(() -> {
			UUID explicitUuid = UUID.randomUUID();
			User user = User.builder()
				.uuid(explicitUuid)
				.email("explicit.persist@traceflow.com")
				.password("hashed-password")
				.firstName("Explicit")
				.lastName("Persist")
				.build();

			entityManager.persist(user);
			entityManager.flush();
			entityManager.clear();

			User reloaded = entityManager.find(User.class, user.getId());
			assertThat(reloaded).isNotNull();
			assertThat(reloaded.getUuid()).isEqualTo(explicitUuid);
		});
	}

	@Test
	void shouldUpdateUpdatedAtAndKeepUuidAndCreatedAtImmutableOnUpdate() {
		executeInRolledBackTransaction(() -> {
			Instant past = Instant.now().minusSeconds(60).truncatedTo(ChronoUnit.MICROS);
			UUID originalUuid = UUID.randomUUID();

			User user = User.builder()
				.uuid(originalUuid)
				.email("update.persist@traceflow.com")
				.password("hashed-password")
				.firstName("Initial")
				.lastName("User")
				.status(UserStatus.ACTIVE)
				.createdAt(past)
				.updatedAt(past)
				.build();

			entityManager.persist(user);
			entityManager.flush();
			entityManager.clear();

			User managed = entityManager.find(User.class, user.getId());
			managed.setFirstName("Updated");
			managed.setUuid(UUID.randomUUID());
			managed.setCreatedAt(Instant.now());

			entityManager.flush();
			entityManager.clear();

			User reloaded = entityManager.find(User.class, user.getId());
			assertThat(reloaded).isNotNull();
			assertThat(reloaded.getFirstName()).isEqualTo("Updated");
			assertThat(reloaded.getUpdatedAt()).isAfter(past);
			assertThat(reloaded.getUuid()).isEqualTo(originalUuid);
			assertThat(reloaded.getCreatedAt()).isEqualTo(past);
		});
	}

	@Test
	void shouldRejectNullRequiredFields() {
		assertPersistFailsInNewTransaction(() -> {
			User user = User.builder()
				.email(null)
				.password("hashed-password")
				.firstName("Alice")
				.lastName("Silva")
				.build();
			entityManager.persist(user);
			entityManager.flush();
		});

		assertPersistFailsInNewTransaction(() -> {
			User user = User.builder()
				.email("null.password.entity@traceflow.com")
				.password(null)
				.firstName("Alice")
				.lastName("Silva")
				.build();
			entityManager.persist(user);
			entityManager.flush();
		});

		assertPersistFailsInNewTransaction(() -> {
			User user = User.builder()
				.email("null.firstname.entity@traceflow.com")
				.password("hashed-password")
				.firstName(null)
				.lastName("Silva")
				.build();
			entityManager.persist(user);
			entityManager.flush();
		});

		assertPersistFailsInNewTransaction(() -> {
			User user = User.builder()
				.email("null.lastname.entity@traceflow.com")
				.password("hashed-password")
				.firstName("Alice")
				.lastName(null)
				.build();
			entityManager.persist(user);
			entityManager.flush();
		});
	}

	@Test
	void shouldRejectDuplicateEmailCaseInsensitiveAndDuplicateUuid() {
		executeInRolledBackTransaction(() -> {
			User first = User.builder()
				.email("Alice.Duplicate@Traceflow.com")
				.password("hashed-password")
				.firstName("Alice")
				.lastName("Silva")
				.build();
			entityManager.persist(first);
			entityManager.flush();

			User duplicateEmail = User.builder()
				.email("alice.duplicate@traceflow.com")
				.password("hashed-password")
				.firstName("Alice")
				.lastName("Silva")
				.build();

			assertThatThrownBy(() -> {
				entityManager.persist(duplicateEmail);
				entityManager.flush();
			})
				.isInstanceOfAny(PersistenceException.class, DataIntegrityViolationException.class)
				.satisfies(ex -> assertThat(extractSqlState(ex)).isEqualTo("23505"));
		});

		executeInRolledBackTransaction(() -> {
			UUID sharedUuid = UUID.randomUUID();

			User first = User.builder()
				.uuid(sharedUuid)
				.email("first.uuid.entity@traceflow.com")
				.password("hashed-password")
				.firstName("First")
				.lastName("User")
				.build();
			entityManager.persist(first);
			entityManager.flush();

			User duplicateUuid = User.builder()
				.uuid(sharedUuid)
				.email("second.uuid.entity@traceflow.com")
				.password("hashed-password")
				.firstName("Second")
				.lastName("User")
				.build();

			assertThatThrownBy(() -> {
				entityManager.persist(duplicateUuid);
				entityManager.flush();
			})
				.isInstanceOfAny(PersistenceException.class, DataIntegrityViolationException.class)
				.satisfies(ex -> assertThat(extractSqlState(ex)).isEqualTo("23505"));
		});
	}

	private void executeInRolledBackTransaction(Runnable action) {
		TransactionTemplate template = new TransactionTemplate(transactionManager);
		template.executeWithoutResult(status -> {
			status.setRollbackOnly();
			action.run();
		});
	}

	private void assertPersistFailsInNewTransaction(Runnable action) {
		TransactionTemplate template = new TransactionTemplate(transactionManager);
		template.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
		template.executeWithoutResult(status -> {
			status.setRollbackOnly();
			assertThatThrownBy(action::run)
				.isInstanceOfAny(PersistenceException.class, DataIntegrityViolationException.class);
		});
	}

	private String extractSqlState(Throwable throwable) {
		Throwable current = throwable;

		while (current != null) {
			if (current instanceof SQLException sqlException && sqlException.getSQLState() != null) {
				return sqlException.getSQLState();
			}

			current = current.getCause();
		}

		return null;
	}
}
