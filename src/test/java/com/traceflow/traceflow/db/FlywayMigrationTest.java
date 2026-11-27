package com.traceflow.traceflow.db;

import static org.assertj.core.api.Assertions.assertThat;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationState;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
class FlywayMigrationTest {

	@Autowired
	private ApplicationContext applicationContext;

	@Autowired
	private Flyway flyway;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private Environment environment;

	@Test
	void shouldHaveFlywayBeanAndAppliedInitialMigration() {
		assertThat(applicationContext.containsBean("flyway")).isTrue();
		assertThat(environment.getProperty("spring.jpa.hibernate.ddl-auto")).isEqualTo("validate");

		assertThat(flyway.info().applied())
			.anySatisfy(migration -> {
				assertThat(migration.getVersion().getVersion()).isEqualTo("1");
				assertThat(migration.getState()).isEqualTo(MigrationState.SUCCESS);
			});

		Integer historyTableCount = jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'public' AND table_name = 'flyway_schema_history'",
			Integer.class
		);
		assertThat(historyTableCount).isEqualTo(1);

		Integer appliedV1Count = jdbcTemplate.queryForObject(
			"SELECT COUNT(*) FROM flyway_schema_history WHERE version = '1' AND success = true",
			Integer.class
		);
		assertThat(appliedV1Count).isEqualTo(1);
	}
}
