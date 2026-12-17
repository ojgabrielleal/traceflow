package com.traceflow.traceflow.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import com.traceflow.traceflow.dto.monitoringevent.MonitoringEventRequest;
import com.traceflow.traceflow.dto.monitoringevent.MonitoringEventResponse;
import com.traceflow.traceflow.dto.visitordevice.VisitorDeviceRequest;
import com.traceflow.traceflow.entity.MonitoringEvent;
import com.traceflow.traceflow.entity.VisitorDevice;
import com.traceflow.traceflow.exception.InvalidMonitoringEventDataException;
import com.traceflow.traceflow.mapper.MonitoringEventMapper;
import com.traceflow.traceflow.repository.MonitoringEventRepository;
import com.traceflow.traceflow.repository.VisitorDeviceRepository;
import com.traceflow.traceflow.service.validations.MonitoringEventValidation;

@ExtendWith(MockitoExtension.class)
class MonitoringEventServiceTest {

	@Mock
	private MonitoringEventRepository monitoringEventRepository;

	@Mock
	private VisitorDeviceRepository visitorDeviceRepository;

	@Mock
	private VisitorDeviceService visitorDeviceService;

	@Spy
	private MonitoringEventValidation monitoringEventValidation = new MonitoringEventValidation();

	@Spy
	private MonitoringEventMapper monitoringEventMapper = new MonitoringEventMapper();

	@InjectMocks
	private MonitoringEventService monitoringEventService;

	@Test
	void indexShouldReturnAllRegisteredMonitoringEvents() {
		UUID eventUuid = UUID.randomUUID();
		UUID visitorDeviceId = UUID.randomUUID();
		Instant now = Instant.parse("2026-12-07T12:00:00Z");
		MonitoringEvent event = MonitoringEvent.builder()
			.uuid(eventUuid)
			.visitorDeviceId(visitorDeviceId)
			.sessionId("session-123")
			.eventType("page_view")
			.pageUrl("https://traceflow.dev/home")
			.createdAt(now)
			.build();

		when(monitoringEventRepository.findAll())
			.thenReturn(List.of(event));

		List<MonitoringEventResponse> responses = monitoringEventService.index();

		assertEquals(1, responses.size());
		assertEquals(eventUuid, responses.get(0).uuid());
		assertEquals(visitorDeviceId, responses.get(0).visitorDeviceId());
		assertEquals("page_view", responses.get(0).eventType());
		verify(monitoringEventRepository).findAll();
	}

	@Test
	void storeShouldRegisterEventForExistingVisitorDeviceId() {
		UUID visitorDeviceId = UUID.randomUUID();
		Instant occurredAt = Instant.parse("2026-12-07T12:00:00Z");
		Map<String, Object> location = Map.of("country", "BR", "city", "Sao Paulo");
		Map<String, Object> requestData = Map.of("method", "GET", "path", "/home");
		VisitorDevice existingDevice = VisitorDevice.builder()
			.uuid(visitorDeviceId)
			.deviceToken("device-token-1")
			.build();
		MonitoringEventRequest request = new MonitoringEventRequest(
			visitorDeviceId,
			null,
			"session-123",
			"page_view",
			"https://traceflow.dev/home",
			"https://google.com",
			"127.0.0.1",
			location,
			requestData,
			occurredAt
		);

		when(visitorDeviceRepository.findByUuid(visitorDeviceId))
			.thenReturn(Optional.of(existingDevice));
		when(monitoringEventRepository.save(any(MonitoringEvent.class)))
			.thenAnswer(invocation -> invocation.getArgument(0));

		MonitoringEventResponse saved = monitoringEventService.store(request);

		assertEquals(visitorDeviceId, saved.visitorDeviceId());
		assertEquals("session-123", saved.sessionId());
		assertEquals("page_view", saved.eventType());
		assertEquals("https://traceflow.dev/home", saved.pageUrl());
		assertEquals(location, saved.location());
		assertEquals(requestData, saved.requestData());
		assertEquals(occurredAt, saved.occurredAt());
		assertNotNull(saved.createdAt());
		verify(visitorDeviceRepository).findByUuid(visitorDeviceId);
		verifyNoInteractions(visitorDeviceService);
		verify(monitoringEventRepository).save(any(MonitoringEvent.class));
	}

	@Test
	void storeShouldEnrichEventIpAndVisitorDeviceMetadataFromHttpRequest() {
		UUID visitorDeviceId = UUID.randomUUID();
		VisitorDeviceRequest visitorDevice = new VisitorDeviceRequest(
			"device-token-enrich",
			null,
			null,
			null,
			"pt-BR",
			"America/Sao_Paulo",
			"1920x1080",
			"10.0.0.1",
			null
		);
		MonitoringEventRequest request = new MonitoringEventRequest(
			null,
			visitorDevice,
			"session-enrich",
			"page_view",
			"https://traceflow.dev/pricing",
			null,
			"10.0.0.1",
			null,
			null,
			null
		);
		VisitorDevice savedDevice = VisitorDevice.builder()
			.uuid(visitorDeviceId)
			.deviceToken("device-token-enrich")
			.build();

		when(visitorDeviceService.registerOrUpdate(any(VisitorDeviceRequest.class)))
			.thenReturn(savedDevice);
		when(monitoringEventRepository.save(any(MonitoringEvent.class)))
			.thenAnswer(invocation -> invocation.getArgument(0));

		MonitoringEventResponse saved = monitoringEventService.store(
			request,
			"203.0.113.50",
			"Mozilla/5.0 (Windows NT 10.0; Win64; x64)"
		);

		ArgumentCaptor<VisitorDeviceRequest> deviceCaptor = ArgumentCaptor.forClass(VisitorDeviceRequest.class);
		verify(visitorDeviceService).registerOrUpdate(deviceCaptor.capture());

		assertEquals("203.0.113.50", saved.ipAddress());
		assertEquals("203.0.113.50", deviceCaptor.getValue().lastIp());
		assertEquals("Mozilla/5.0 (Windows NT 10.0; Win64; x64)", deviceCaptor.getValue().userAgent());
	}

	@Test
	void storeShouldRegisterVisitorDeviceAutomaticallyWhenVisitorDevicePayloadIsProvided() {
		UUID generatedVisitorUuid = UUID.randomUUID();
		VisitorDeviceRequest visitorDeviceRequest = new VisitorDeviceRequest(
			"new-device-token",
			"fp-hash",
			null,
			"Mozilla/5.0",
			"pt-BR",
			"America/Sao_Paulo",
			"1920x1080",
			"127.0.0.1",
			Map.of("country", "BR")
		);
		VisitorDevice registeredDevice = VisitorDevice.builder()
			.uuid(generatedVisitorUuid)
			.deviceToken("new-device-token")
			.build();
		MonitoringEventRequest request = new MonitoringEventRequest(
			null,
			visitorDeviceRequest,
			"session-456",
			"click",
			"https://traceflow.dev/pricing",
			null,
			"127.0.0.1",
			null,
			null,
			Instant.parse("2026-12-07T12:05:00Z")
		);

		when(visitorDeviceService.registerOrUpdate(visitorDeviceRequest))
			.thenReturn(registeredDevice);
		when(monitoringEventRepository.save(any(MonitoringEvent.class)))
			.thenAnswer(invocation -> invocation.getArgument(0));

		MonitoringEventResponse saved = monitoringEventService.store(request);

		assertEquals(generatedVisitorUuid, saved.visitorDeviceId());
		assertEquals("click", saved.eventType());
		verify(visitorDeviceService).registerOrUpdate(visitorDeviceRequest);
		verifyNoInteractions(visitorDeviceRepository);
		verify(monitoringEventRepository).save(any(MonitoringEvent.class));
	}

	@Test
	void storeShouldThrowExceptionWhenVisitorDeviceIdIsNotFoundAndVisitorDeviceIsNull() {
		UUID unknownVisitorId = UUID.randomUUID();
		MonitoringEventRequest request = new MonitoringEventRequest(
			unknownVisitorId,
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

		when(visitorDeviceRepository.findByUuid(unknownVisitorId))
			.thenReturn(Optional.empty());

		assertThrows(
			InvalidMonitoringEventDataException.class,
			() -> monitoringEventService.store(request)
		);

		verifyNoInteractions(monitoringEventRepository);
	}

	@Test
	void storeShouldThrowExceptionWhenVisitorDeviceIdAndVisitorDeviceAreBothNull() {
		MonitoringEventRequest request = new MonitoringEventRequest(
			null,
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
			() -> monitoringEventService.store(request)
		);

		verifyNoInteractions(monitoringEventRepository);
	}

	@Test
	void storeShouldThrowExceptionWhenEventTypeIsBlank() {
		MonitoringEventRequest request = new MonitoringEventRequest(
			UUID.randomUUID(),
			null,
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
			() -> monitoringEventService.store(request)
		);

		verifyNoInteractions(monitoringEventRepository);
	}
}
