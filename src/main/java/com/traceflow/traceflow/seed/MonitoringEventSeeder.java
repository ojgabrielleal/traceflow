package com.traceflow.traceflow.seed;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.traceflow.traceflow.entity.MonitoringEvent;
import com.traceflow.traceflow.entity.VisitorDevice;
import com.traceflow.traceflow.repository.MonitoringEventRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Seeder de desenvolvimento responsável por criar eventos de monitoramento de exemplo.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class MonitoringEventSeeder {

	private final MonitoringEventRepository monitoringEventRepository;

	public void seed(List<VisitorDevice> devices) {
		if (devices == null || devices.isEmpty()) {
			return;
		}

		VisitorDevice primaryDevice = devices.get(0);
		VisitorDevice secondaryDevice = devices.size() > 1 ? devices.get(1) : primaryDevice;
		Instant now = Instant.now();

		createIfAbsent(
			"seed-event-001",
			primaryDevice.getUuid(),
			"seed-session-001",
			"page_view",
			"http://localhost:5173/",
			null,
			"127.0.0.1",
			Map.of("country", "BR", "city", "Sao Paulo"),
			Map.of("source", "seed"),
			now.minus(3, ChronoUnit.HOURS)
		);

		createIfAbsent(
			"seed-event-002",
			primaryDevice.getUuid(),
			"seed-session-001",
			"click",
			"http://localhost:5173/analytics",
			"http://localhost:5173/",
			"127.0.0.1",
			Map.of("country", "BR", "city", "Sao Paulo"),
			Map.of("target", "nav-analytics", "source", "seed"),
			now.minus(2, ChronoUnit.HOURS)
		);

		createIfAbsent(
			"seed-event-003",
			secondaryDevice.getUuid(),
			"seed-session-002",
			"page_view",
			"http://localhost:5173/login",
			"https://google.com",
			"192.168.0.10",
			Map.of("country", "BR", "city", "Curitiba"),
			Map.of("source", "seed"),
			now.minus(45, ChronoUnit.MINUTES)
		);

		createIfAbsent(
			"seed-event-004",
			secondaryDevice.getUuid(),
			"seed-session-002",
			"custom",
			"http://localhost:5173/dashboard",
			"http://localhost:5173/login",
			"192.168.0.10",
			Map.of("country", "BR", "city", "Curitiba"),
			Map.of("action", "demo_visit", "source", "seed"),
			now.minus(15, ChronoUnit.MINUTES)
		);
	}

	private void createIfAbsent(
		String key,
		UUID visitorDeviceId,
		String sessionId,
		String eventType,
		String pageUrl,
		String referrer,
		String ipAddress,
		Map<String, Object> location,
		Map<String, Object> requestData,
		Instant occurredAt
	) {
		UUID deterministicUuid = UUID.nameUUIDFromBytes(key.getBytes(StandardCharsets.UTF_8));

		if (monitoringEventRepository.findByUuid(deterministicUuid).isPresent()) {
			return;
		}

		MonitoringEvent event = MonitoringEvent.builder()
			.uuid(deterministicUuid)
			.visitorDeviceId(visitorDeviceId)
			.sessionId(sessionId)
			.eventType(eventType)
			.pageUrl(pageUrl)
			.referrer(referrer)
			.ipAddress(ipAddress)
			.location(location)
			.requestData(requestData)
			.occurredAt(occurredAt)
			.build();

		monitoringEventRepository.save(event);

		log.info("MonitoringEventSeeder: evento de exemplo criado ({}).", key);
	}
}
