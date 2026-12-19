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
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import com.traceflow.traceflow.dto.visitordevice.VisitorDeviceRequest;
import com.traceflow.traceflow.entity.VisitorDevice;
import com.traceflow.traceflow.exception.InvalidVisitorDeviceDataException;
import com.traceflow.traceflow.factory.VisitorDeviceFactory;
import com.traceflow.traceflow.mapper.VisitorDeviceMapper;
import com.traceflow.traceflow.repository.VisitorDeviceRepository;
import com.traceflow.traceflow.service.validations.VisitorDeviceValidation;

@ExtendWith(MockitoExtension.class)
class VisitorDeviceServiceTest {

	@Mock
	private VisitorDeviceRepository visitorDeviceRepository;

	@Spy
	private VisitorDeviceValidation visitorDeviceValidation = new VisitorDeviceValidation();

	@Spy
	private VisitorDeviceMapper visitorDeviceMapper = new VisitorDeviceMapper();

	@InjectMocks
	private VisitorDeviceService visitorDeviceService;

	@Test
	void shouldRegisterNewVisitorDeviceWhenTokenDoesNotExist() {
		String deviceToken = "dev-token-123";
		UUID userId = UUID.randomUUID();
		Map<String, Object> location = Map.of("country", "BR", "city", "Sao Paulo");
		VisitorDeviceRequest request = VisitorDeviceFactory.visitorDeviceRequest(deviceToken, userId);

		when(visitorDeviceRepository.findByDeviceToken(deviceToken))
				.thenReturn(Optional.empty());
		when(visitorDeviceRepository.save(any(VisitorDevice.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		VisitorDevice saved = visitorDeviceService.registerOrUpdate(request);

		assertEquals(deviceToken, saved.getDeviceToken());
		assertEquals(VisitorDeviceFactory.DEFAULT_FINGERPRINT_HASH, saved.getFingerprintHash());
		assertEquals(userId, saved.getUserId());
		assertEquals("pt-BR", saved.getLanguage());
		assertEquals(VisitorDeviceFactory.DEFAULT_LAST_IP, saved.getLastIp());
		assertEquals(VisitorDeviceFactory.DEFAULT_LAST_LOCATION, saved.getLastLocation());
		assertNotNull(saved.getFirstSeenAt());
		assertNotNull(saved.getLastSeenAt());
		verify(visitorDeviceRepository).save(any(VisitorDevice.class));
	}

	@Test
	void shouldUpdateExistingVisitorDeviceWhenTokenAlreadyExists() {
		String deviceToken = "dev-token-123";
		Instant originalFirstSeen = Instant.parse("2026-01-01T10:00:00Z");
		VisitorDevice existing = VisitorDevice.builder()
			.id(1L)
			.uuid(UUID.randomUUID())
			.deviceToken(deviceToken)
			.fingerprintHash("old-hash")
			.lastIp("10.0.0.1")
			.firstSeenAt(originalFirstSeen)
			.lastSeenAt(originalFirstSeen)
			.build();
		VisitorDeviceRequest request = new VisitorDeviceRequest(
			deviceToken,
			null,
			null,
			"Chrome/130",
			null,
			null,
			null,
			"192.168.0.10",
			null
		);

		when(visitorDeviceRepository.findByDeviceToken(deviceToken))
				.thenReturn(Optional.of(existing));
		when(visitorDeviceRepository.save(any(VisitorDevice.class)))
				.thenAnswer(invocation -> invocation.getArgument(0));

		VisitorDevice updated = visitorDeviceService.registerOrUpdate(request);

		assertEquals("old-hash", updated.getFingerprintHash());
		assertEquals("Chrome/130", updated.getUserAgent());
		assertEquals("192.168.0.10", updated.getLastIp());
		assertEquals(originalFirstSeen, updated.getFirstSeenAt());
		verify(visitorDeviceRepository).save(existing);
	}

	@Test
	void shouldThrowExceptionWhenDeviceTokenIsBlank() {
		VisitorDeviceRequest request = new VisitorDeviceRequest(
			"   ",
			null,
			null,
			null,
			null,
			null,
			null,
			null,
			null
		);

		assertThrows(
			InvalidVisitorDeviceDataException.class,
			() -> visitorDeviceService.registerOrUpdate(request)
		);

		verifyNoInteractions(visitorDeviceRepository);
	}
}
