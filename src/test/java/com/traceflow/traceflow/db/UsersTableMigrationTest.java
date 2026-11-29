package com.traceflow.traceflow.db;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationState;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.env.Environment;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest
class UsersTableMigrationTest {

	@Autowired
	private Flyway flyway;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private Environment environment;

	@Autowired
	private PlatformTransactionManager transactionManager;

	@Test
	void shouldApplyV2MigrationSuccessfully() {
		assertThat(environment.getProperty("spring.jpa.hibernate.ddl-auto")).isEqualTo("validate");

		assertThat(flyway.info().applied())
			.anySatisfy(migration -> {
				assertThat(migration.getVersion().getVersion()).isEqualTo("2");
				assertThat(migration.getState()).isEqualTo(MigrationState.SUCCESS);
			});

		Integer appliedV2Count = jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM flyway_schema_history WHERE version = '2' AND success = true",
			Integer.class
		);
		assertThat(appliedV2Count).isEqualTo(1);
	}

	@Test
	void shouldCreateUsersTableWithExpectedSchemaConstraintsAndIndexes() {
		List<Map<String, Object>> columns = jdbcTemplate.queryForList(
			"""
			SELECT column_name, data_type, character_maximum_length, is_nullable, column_default, is_identity, identity_generation
			FROM information_schema.columns
			WHERE table_schema = 'public' AND table_name = 'users'
			"""
		);

		Map<String, Map<String, Object>> columnsByName = columns.stream()
			.collect(Collectors.toMap(row -> (String) row.get("column_name"), Function.identity()));

		assertThat(columnsByName).containsOnlyKeys(
			"id", "uuid", "email", "password", "first_name", "last_name", "status", "created_at", "updated_at"
		);

		Map<String, Object> idCol = columnsByName.get("id");
		assertThat(idCol.get("data_type")).isEqualTo("bigint");
		assertThat(idCol.get("is_nullable")).isEqualTo("NO");
		assertThat(idCol.get("is_identity")).isEqualTo("YES");
		assertThat(idCol.get("identity_generation")).isEqualTo("ALWAYS");

		Map<String, Object> uuidCol = columnsByName.get("uuid");
		assertThat(uuidCol.get("data_type")).isEqualTo("uuid");
		assertThat(uuidCol.get("is_nullable")).isEqualTo("NO");
		assertThat((String) uuidCol.get("column_default")).containsIgnoringCase("gen_random_uuid()");

		assertVarcharColumn(columnsByName.get("email"), 255);
		assertVarcharColumn(columnsByName.get("password"), 255);
		assertVarcharColumn(columnsByName.get("first_name"), 100);
		assertVarcharColumn(columnsByName.get("last_name"), 100);

		Map<String, Object> statusCol = columnsByName.get("status");
		assertVarcharColumn(statusCol, 30);
		assertThat((String) statusCol.get("column_default")).contains("'ACTIVE'");

		Map<String, Object> createdAtCol = columnsByName.get("created_at");
		assertThat(createdAtCol.get("data_type")).isEqualTo("timestamp with time zone");
		assertThat(createdAtCol.get("is_nullable")).isEqualTo("NO");
		assertThat((String) createdAtCol.get("column_default")).containsIgnoringCase("now()");

		Map<String, Object> updatedAtCol = columnsByName.get("updated_at");
		assertThat(updatedAtCol.get("data_type")).isEqualTo("timestamp with time zone");
		assertThat(updatedAtCol.get("is_nullable")).isEqualTo("NO");
		assertThat((String) updatedAtCol.get("column_default")).containsIgnoringCase("now()");

		List<Map<String, Object>> constraints = jdbcTemplate.queryForList(
			"""
			SELECT constraint_name, constraint_type
			FROM information_schema.table_constraints
			WHERE table_schema = 'public' AND table_name = 'users'
			"""
		);

		Map<String, String> constraintsByName = constraints.stream()
			.collect(Collectors.toMap(
				row -> (String) row.get("constraint_name"),
				row -> (String) row.get("constraint_type"),
				(first, second) -> first
			));

		assertThat(constraintsByName)
			.containsEntry("pk_users", "PRIMARY KEY")
			.containsEntry("uq_users_uuid", "UNIQUE")
			.containsEntry("chk_users_status", "CHECK");

		List<Map<String, Object>> indexes = jdbcTemplate.queryForList(
			"""
			SELECT indexname, indexdef
			FROM pg_indexes
			WHERE schemaname = 'public' AND tablename = 'users' AND indexname = 'uq_users_email_lower'
			"""
		);

		assertThat(indexes).hasSize(1);
		String indexDef = (String) indexes.get(0).get("indexdef");
		assertThat(indexDef)
			.containsIgnoringCase("UNIQUE INDEX")
			.containsIgnoringCase("lower(")
			.containsIgnoringCase("email");
	}

	@Test
	void shouldGenerateDefaultsAndAcceptValidStatuses() {
		executeInRolledBackTransaction(() -> {
			Map<String, Object> firstUser = jdbcTemplate.queryForMap(
				"""
				INSERT INTO users (email, password, first_name, last_name)
				VALUES (?, ?, ?, ?)
				RETURNING id, uuid, status, created_at, updated_at
				""",
				"alice.defaults@traceflow.com",
				"hashed-password-1",
				"Alice",
				"Silva"
			);

			long firstId = ((Number) firstUser.get("id")).longValue();
			UUID firstUuid = (UUID) firstUser.get("uuid");
			assertThat(firstId).isPositive();
			assertThat(firstUuid).isNotNull();
			assertThat(firstUser.get("status")).isEqualTo("ACTIVE");
			assertThat(firstUser.get("created_at")).isNotNull();
			assertThat(firstUser.get("updated_at")).isNotNull();

			Map<String, Object> secondUser = jdbcTemplate.queryForMap(
				"""
				INSERT INTO users (email, password, first_name, last_name, status)
				VALUES (?, ?, ?, ?, ?)
				RETURNING id, uuid, status
				""",
				"bob.inactive@traceflow.com",
				"hashed-password-2",
				"Bob",
				"Souza",
				"INACTIVE"
			);

			long secondId = ((Number) secondUser.get("id")).longValue();
			UUID secondUuid = (UUID) secondUser.get("uuid");
			assertThat(secondId).isGreaterThan(firstId);
			assertThat(secondUuid).isNotNull().isNotEqualTo(firstUuid);
			assertThat(secondUser.get("status")).isEqualTo("INACTIVE");
		});
	}

	@Test
	void shouldRejectDuplicateEmailCaseInsensitive() {
		executeInRolledBackTransaction(() -> {
			jdbcTemplate.update(
				"INSERT INTO users (email, password, first_name, last_name) VALUES (?, ?, ?, ?)",
				"Alice.Migration@Traceflow.com",
				"hashed-password",
				"Alice",
				"Silva"
			);

			assertThatThrownBy(() -> jdbcTemplate.update(
				"INSERT INTO users (email, password, first_name, last_name) VALUES (?, ?, ?, ?)",
				"alice.migration@traceflow.com",
				"hashed-password",
				"Alice",
				"Silva"
			))
				.isInstanceOf(DataIntegrityViolationException.class)
				.satisfies(ex -> assertThat(extractSqlState(ex)).isEqualTo("23505"));
		});
	}

	@Test
	void shouldRejectDuplicateUuid() {
		executeInRolledBackTransaction(() -> {
			UUID sharedUuid = UUID.randomUUID();

			jdbcTemplate.update(
				"INSERT INTO users (uuid, email, password, first_name, last_name) VALUES (?, ?, ?, ?, ?)",
				sharedUuid,
				"first.uuid@traceflow.com",
				"hashed-password",
				"First",
				"User"
			);

			assertThatThrownBy(() -> jdbcTemplate.update(
				"INSERT INTO users (uuid, email, password, first_name, last_name) VALUES (?, ?, ?, ?, ?)",
				sharedUuid,
				"second.uuid@traceflow.com",
				"hashed-password",
				"Second",
				"User"
			))
				.isInstanceOf(DataIntegrityViolationException.class)
				.satisfies(ex -> assertThat(extractSqlState(ex)).isEqualTo("23505"));
		});
	}

	@Test
	void shouldRejectNullRequiredColumns() {
		assertInsertFailsWithSqlState("23502", () -> jdbcTemplate.update(
			"INSERT INTO users (uuid, email, password, first_name, last_name) VALUES (?, ?, ?, ?, ?)",
			null, "null.uuid@traceflow.com", "hashed-password", "Alice", "Silva"
		));

		assertInsertFailsWithSqlState("23502", () -> jdbcTemplate.update(
			"INSERT INTO users (email, password, first_name, last_name) VALUES (?, ?, ?, ?)",
			null, "hashed-password", "Alice", "Silva"
		));

		assertInsertFailsWithSqlState("23502", () -> jdbcTemplate.update(
			"INSERT INTO users (email, password, first_name, last_name) VALUES (?, ?, ?, ?)",
			"null.password@traceflow.com", null, "Alice", "Silva"
		));

		assertInsertFailsWithSqlState("23502", () -> jdbcTemplate.update(
			"INSERT INTO users (email, password, first_name, last_name) VALUES (?, ?, ?, ?)",
			"null.firstname@traceflow.com", "hashed-password", null, "Silva"
		));

		assertInsertFailsWithSqlState("23502", () -> jdbcTemplate.update(
			"INSERT INTO users (email, password, first_name, last_name) VALUES (?, ?, ?, ?)",
			"null.lastname@traceflow.com", "hashed-password", "Alice", null
		));

		assertInsertFailsWithSqlState("23502", () -> jdbcTemplate.update(
			"INSERT INTO users (email, password, first_name, last_name, status) VALUES (?, ?, ?, ?, ?)",
			"null.status@traceflow.com", "hashed-password", "Alice", "Silva", null
		));
	}

	@Test
	void shouldRejectInvalidStatusValues() {
		for (String invalidStatus : List.of("PENDING_VERIFICATION", "SUSPENDED", "INVALID")) {
			assertInsertFailsWithSqlState("23514", () -> jdbcTemplate.update(
				"INSERT INTO users (email, password, first_name, last_name, status) VALUES (?, ?, ?, ?, ?)",
				"invalid.status." + invalidStatus.toLowerCase() + "@traceflow.com",
				"hashed-password",
				"Alice",
				"Silva",
				invalidStatus
			));
		}
	}

	private void assertVarcharColumn(Map<String, Object> column, int expectedMaxLength) {
		assertThat(column.get("data_type")).isEqualTo("character varying");
		assertThat(((Number) column.get("character_maximum_length")).intValue()).isEqualTo(expectedMaxLength);
		assertThat(column.get("is_nullable")).isEqualTo("NO");
	}

	private void executeInRolledBackTransaction(Runnable action) {
		TransactionTemplate template = new TransactionTemplate(transactionManager);
		template.executeWithoutResult(status -> {
			status.setRollbackOnly();
			action.run();
		});
	}

	private void assertInsertFailsWithSqlState(String expectedSqlState, Runnable action) {
		TransactionTemplate template = new TransactionTemplate(transactionManager);
		template.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
		template.executeWithoutResult(status -> {
			status.setRollbackOnly();
			assertThatThrownBy(action::run)
				.isInstanceOf(DataIntegrityViolationException.class)
				.satisfies(ex -> assertThat(extractSqlState(ex)).isEqualTo(expectedSqlState));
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
