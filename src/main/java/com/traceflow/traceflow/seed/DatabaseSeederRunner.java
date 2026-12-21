package com.traceflow.traceflow.seed;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import com.traceflow.traceflow.entity.User;
import com.traceflow.traceflow.entity.VisitorDevice;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Orquestra a execução dos seeders na inicialização da aplicação.
 *
 * <p>O seeder de usuário padrão executa em todos os ambientes. Os seeders de
 * dados de exemplo executam apenas em ambiente de desenvolvimento ({@code dev}
 * ou {@code local}) ou quando {@code app.seeders.dev-data-enabled=true}.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DatabaseSeederRunner implements ApplicationRunner {

	private static final Set<String> DEV_PROFILES = Set.of("dev", "local");

	private final Environment environment;
	private final UserSeeder userSeeder;
	private final VisitorDeviceSeeder visitorDeviceSeeder;
	private final MonitoringEventSeeder monitoringEventSeeder;

	@Value("${app.seeders.dev-data-enabled:false}")
	private boolean devDataEnabled;

	@Override
	public void run(ApplicationArguments args) {
		User defaultUser = userSeeder.seed();

		if (!isDevelopmentEnvironment()) {
			log.info("DatabaseSeederRunner: ambiente não é de desenvolvimento; apenas o usuário padrão foi processado.");
			return;
		}

		List<VisitorDevice> devices = visitorDeviceSeeder.seed(defaultUser.getUuid());

		monitoringEventSeeder.seed(devices);

		log.info("DatabaseSeederRunner: todos os seeders de desenvolvimento foram processados.");
	}

	private boolean isDevelopmentEnvironment() {
		if (devDataEnabled) {
			return true;
		}

		return Arrays.stream(environment.getActiveProfiles())
			.map(String::toLowerCase)
			.anyMatch(DEV_PROFILES::contains);
	}
}
