package com.traceflow.traceflow.seed;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.core.env.Environment;
import org.springframework.test.util.ReflectionTestUtils;

import com.traceflow.traceflow.entity.User;
import com.traceflow.traceflow.entity.VisitorDevice;

@ExtendWith(MockitoExtension.class)
class DatabaseSeederRunnerTest {

	@Mock
	private Environment environment;

	@Mock
	private UserSeeder userSeeder;

	@Mock
	private VisitorDeviceSeeder visitorDeviceSeeder;

	@Mock
	private MonitoringEventSeeder monitoringEventSeeder;

	@InjectMocks
	private DatabaseSeederRunner runner;

	@Test
	void shouldRunOnlyUserSeederOutsideDevelopmentEnvironment() {
		User admin = User.builder()
			.uuid(UUID.randomUUID())
			.email(UserSeeder.DEFAULT_ADMIN_EMAIL)
			.build();

		ReflectionTestUtils.setField(runner, "devDataEnabled", false);

		when(userSeeder.seed())
			.thenReturn(admin);
		when(environment.getActiveProfiles())
			.thenReturn(new String[] { "prod" });

		runner.run(new DefaultApplicationArguments());

		verify(userSeeder).seed();
		verify(visitorDeviceSeeder, never()).seed(admin.getUuid());
		verify(monitoringEventSeeder, never()).seed(List.of());
	}

	@Test
	void shouldRunAllSeedersWhenDevProfileIsActive() {
		User admin = User.builder()
			.uuid(UUID.randomUUID())
			.email(UserSeeder.DEFAULT_ADMIN_EMAIL)
			.build();
		List<VisitorDevice> devices = List.of(
			VisitorDevice.builder().uuid(UUID.randomUUID()).build()
		);

		ReflectionTestUtils.setField(runner, "devDataEnabled", false);

		when(userSeeder.seed())
			.thenReturn(admin);
		when(environment.getActiveProfiles())
			.thenReturn(new String[] { "dev" });
		when(visitorDeviceSeeder.seed(admin.getUuid()))
			.thenReturn(devices);

		runner.run(new DefaultApplicationArguments());

		verify(userSeeder).seed();
		verify(visitorDeviceSeeder).seed(admin.getUuid());
		verify(monitoringEventSeeder).seed(devices);
	}

	@Test
	void shouldRunAllSeedersWhenDevDataFlagIsEnabled() {
		User admin = User.builder()
			.uuid(UUID.randomUUID())
			.email(UserSeeder.DEFAULT_ADMIN_EMAIL)
			.build();
		List<VisitorDevice> devices = List.of(
			VisitorDevice.builder().uuid(UUID.randomUUID()).build()
		);

		ReflectionTestUtils.setField(runner, "devDataEnabled", true);

		when(userSeeder.seed())
			.thenReturn(admin);
		when(visitorDeviceSeeder.seed(admin.getUuid()))
			.thenReturn(devices);

		runner.run(new DefaultApplicationArguments());

		verify(userSeeder).seed();
		verify(visitorDeviceSeeder).seed(admin.getUuid());
		verify(monitoringEventSeeder).seed(devices);
	}
}
