package com.traceflow.traceflow.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import com.traceflow.traceflow.dto.monitoringevent.MonitoringEventRequest;
import com.traceflow.traceflow.entity.MonitoringEvent;
import com.traceflow.traceflow.exception.InvalidMonitoringEventDataException;
import com.traceflow.traceflow.mapper.MonitoringEventMapper;
import com.traceflow.traceflow.repository.MonitoringEventRepository;
import com.traceflow.traceflow.service.validation.MonitoringEventValidation;

@ExtendWith(MockitoExtension.class)
class MonitoringEventServiceTest {

	@Mock
	private MonitoringEventRepository monitoringEventRepository;

	@Spy
	private MonitoringEventValidation monitoringEventValidation = new MonitoringEventValidation();

	@Spy
	private MonitoringEventMapper monitoringEventMapper = new MonitoringEventMapper();

	@InjectMocks
	private MonitoringEventService monitoringEventService;

	@Test
	void shouldRegisterMonitoringEventWhenRequestIsValid() {
		UUID visitorDeviceId = UUID.randomUUID();
		Instant occurredAt = Instant.parse("2026-12-07T12:00:00Z");
		Map<String, Object> location = Map.of("country", "BR", "city", "Sao Paulo");
		Map<String, Object> requestData = Map.of("method", "GET", "path", "/home");
		MonitoringEventRequest request = new MonitoringEventRequest(
			visitorDeviceId,
			"session-123",
			"page_view",
			"https://traceflow.dev/home",
			"https://google.com",
			"127.0.0.1",
			location,
			requestData,
			occurredAt
		);

		when(monitoringEventRepository.save(any(MonitoringEvent.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		MonitoringEvent saved = monitoringEventService.register(request);

		assertEquals(visitorDeviceId, saved.getVisitorDeviceId());
		assertEquals("session-123", saved.getSessionId());
		assertEquals("page_view", saved.getEventType());
		assertEquals("https://traceflow.dev/home", saved.getPageUrl());
		assertEquals(location, saved.getLocation());
		assertEquals(requestData, saved.getRequestData());
		assertEquals(occurredAt, saved.getOccurredAt());
		assertNotNull(saved.getCreatedAt());
		verify(monitoringEventRepository).save(any(MonitoringEvent.class));
	}

	@Test
	void shouldThrowExceptionWhenVisitorDeviceIdIsNull() {
		MonitoringEventRequest request = new MonitoringEventRequest(
			null,
			"session-123",
			"page_view",
			null,
			null,
			null,
			null,
			null,
			null
		);

		assertThrows(
			InvalidMonitoringEventDataException.class,
			() -> monitoringEventService.register(request)
		);

		verifyNoInteractions(monitoringEventRepository);
	}

	@Test
	void shouldThrowExceptionWhenEventTypeIsBlank() {
		MonitoringEventRequest request = new MonitoringEventRequest(
			UUID.randomUUID(),
			"session-123",
			"   ",
			null,
			null,
			null,
			null,
			null,
			null
		);

		assertThrows(
			InvalidMonitoringEventDataException.class,
			() -> monitoringEventService.register(request)
		);

		verifyNoInteractions(monitoringEventRepository);
	}
}
