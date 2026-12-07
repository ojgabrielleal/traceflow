package com.traceflow.traceflow.mapper;

import java.time.Instant;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.traceflow.traceflow.dto.visitordevice.VisitorDeviceRegisterRequest;
import com.traceflow.traceflow.dto.visitordevice.VisitorDeviceResponse;
import com.traceflow.traceflow.entity.VisitorDevice;
import com.traceflow.traceflow.exception.InvalidVisitorDeviceDataException;

/**
 * Mapper responsável por centralizar as conversões entre {@link VisitorDevice} e seus DTOs.
 */
@Component
public class VisitorDeviceMapper {

	/**
	 * Constrói uma nova entidade {@link VisitorDevice} a partir de {@link VisitorDeviceRegisterRequest}.
	 */
	public VisitorDevice toEntity(VisitorDeviceRegisterRequest request) {
		if (request == null) {
			throw new InvalidVisitorDeviceDataException(
				"Payload de dispositivo visitante é obrigatório"
			);
		}

		Instant now = Instant.now();

		VisitorDevice device = VisitorDevice.builder()
			.deviceToken(request.deviceToken().trim())
			.firstSeenAt(now)
			.lastSeenAt(now)
			.build();

		return toEntity(request, device);
	}

	/**
	 * Atualiza os dados permitidos de uma entidade {@link VisitorDevice} existente a partir de {@link VisitorDeviceRegisterRequest}.
	 */
	public VisitorDevice toEntity(VisitorDeviceRegisterRequest request, VisitorDevice existing) {
		if (request == null) {
			throw new InvalidVisitorDeviceDataException(
				"Payload de dispositivo visitante é obrigatório"
			);
		}

		if (existing == null) {
			throw new InvalidVisitorDeviceDataException(
				"Entidade de dispositivo visitante existente é obrigatória"
			);
		}

		updateIdentification(existing, request);
		updateEnvironment(existing, request);
		updateNetworkAndLocation(existing, request.lastIp(), request.lastLocation());

		existing.setLastSeenAt(Instant.now());
		return existing;
	}

	/**
	 * Converte uma entidade {@link VisitorDevice} para {@link VisitorDeviceResponse}.
	 */
	public VisitorDeviceResponse toResponse(VisitorDevice device) {
		if (device == null) {
			throw new InvalidVisitorDeviceDataException("Entidade de dispositivo visitante é obrigatória");
		}

		return new VisitorDeviceResponse(
			device.getUuid(),
			device.getDeviceToken(),
			device.getFingerprintHash(),
			device.getUserId(),
			device.getUserAgent(),
			device.getLanguage(),
			device.getTimezone(),
			device.getScreenResolution(),
			device.getLastIp(),
			device.getLastLocation(),
			device.getFirstSeenAt(),
			device.getLastSeenAt()
		);
	}

	private void updateIdentification(VisitorDevice device, VisitorDeviceRegisterRequest request) {
		if (hasText(request.fingerprintHash())) {
			device.setFingerprintHash(request.fingerprintHash().trim());
		}

		if (request.userId() != null) {
			device.setUserId(request.userId());
		}
	}

	private void updateEnvironment(VisitorDevice device, VisitorDeviceRegisterRequest request) {
		if (hasText(request.userAgent())) {
			device.setUserAgent(request.userAgent());
		}

		if (hasText(request.language())) {
			device.setLanguage(request.language().trim());
		}

		if (hasText(request.timezone())) {
			device.setTimezone(request.timezone().trim());
		}

		if (hasText(request.screenResolution())) {
			device.setScreenResolution(request.screenResolution().trim());
		}
	}

	private void updateNetworkAndLocation(
		VisitorDevice device,
		String lastIp,
		Map<String, Object> lastLocation
	) 
	{
		if (hasText(lastIp)) {
			device.setLastIp(lastIp.trim());
		}

		if (lastLocation != null && !lastLocation.isEmpty()) {
			device.setLastLocation(lastLocation);
		}
	}

	private boolean hasText(String value) {
		return value != null && !value.isBlank();
	}
}
