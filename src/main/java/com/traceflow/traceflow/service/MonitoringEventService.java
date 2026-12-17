package com.traceflow.traceflow.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

import lombok.RequiredArgsConstructor;

/**
 * Serviço responsável pela listagem e registro de eventos de monitoramento.
 */
@Service
@RequiredArgsConstructor
public class MonitoringEventService {

	private final MonitoringEventRepository monitoringEventRepository;
	private final MonitoringEventValidation monitoringEventValidation;
	private final MonitoringEventMapper monitoringEventMapper;
	private final VisitorDeviceRepository visitorDeviceRepository;
	private final VisitorDeviceService visitorDeviceService;

	/**
	 * Lista todos os eventos de monitoramento registrados.
	 */
	@Transactional(readOnly = true)
	public List<MonitoringEventResponse> index() {
		return monitoringEventRepository.findAll()
			.stream()
			.map(monitoringEventMapper::toResponse)
			.toList();
	}

	/**
	 * Registra um novo evento de monitoramento vinculado a um dispositivo visitante,
	 * cadastrando automaticamente o visitante caso ainda não esteja registrado.
	 */
	@Transactional
	public MonitoringEventResponse store(MonitoringEventRequest request) {
		return store(request, null, null);
	}

	/**
	 * Registra um novo evento de monitoramento enriquecendo automaticamente o IP real do cliente
	 * e utilizando o cabeçalho {@code User-Agent} como fallback para o dispositivo visitante.
	 */
	@Transactional
	public MonitoringEventResponse store(MonitoringEventRequest request, String clientIp, String requestUserAgent) {
		monitoringEventValidation.validateRequest(request);

		String normalizedClientIp = normalizeText(clientIp);
		String normalizedUserAgent = normalizeText(requestUserAgent);

		UUID visitorDeviceId = resolveVisitorDeviceId(request, normalizedClientIp, normalizedUserAgent);
		MonitoringEvent event = monitoringEventMapper.toEntity(request, visitorDeviceId);

		if (normalizedClientIp != null) {
			event.setIpAddress(normalizedClientIp);
		}

		MonitoringEvent saved = monitoringEventRepository.save(event);

		return monitoringEventMapper.toResponse(saved);
	}

	private UUID resolveVisitorDeviceId(MonitoringEventRequest request, String clientIp, String requestUserAgent) {
		if (request.visitorDevice() != null) {
			VisitorDeviceRequest enrichedDeviceRequest = enrichVisitorDeviceRequest(
				request.visitorDevice(),
				clientIp,
				requestUserAgent
			);
			VisitorDevice device = visitorDeviceService.registerOrUpdate(enrichedDeviceRequest);

			return device.getUuid();
		}

		VisitorDevice existingDevice = visitorDeviceRepository.findByUuid(request.visitorDeviceId())
			.orElseThrow(() -> new InvalidMonitoringEventDataException("Dispositivo visitante não encontrado para o UUID informado"));

		if (clientIp != null) {
			existingDevice.setLastIp(clientIp);
			visitorDeviceRepository.save(existingDevice);
		}

		return existingDevice.getUuid();
	}

	private VisitorDeviceRequest enrichVisitorDeviceRequest(
		VisitorDeviceRequest visitorDevice,
		String clientIp,
		String requestUserAgent
	) {
		String resolvedIp = clientIp != null ? clientIp : visitorDevice.lastIp();
		String resolvedUserAgent = normalizeText(visitorDevice.userAgent()) != null
			? visitorDevice.userAgent()
			: requestUserAgent;

		return new VisitorDeviceRequest(
			visitorDevice.deviceToken(),
			visitorDevice.fingerprintHash(),
			visitorDevice.userId(),
			resolvedUserAgent,
			visitorDevice.language(),
			visitorDevice.timezone(),
			visitorDevice.screenResolution(),
			resolvedIp,
			visitorDevice.lastLocation()
		);
	}

	private String normalizeText(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}

		return value.trim();
	}
}
