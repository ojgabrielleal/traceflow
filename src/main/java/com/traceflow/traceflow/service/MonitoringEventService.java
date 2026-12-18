package com.traceflow.traceflow.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.traceflow.traceflow.dto.PageResponse;
import com.traceflow.traceflow.dto.monitoringevent.MonitoringEventRequest;
import com.traceflow.traceflow.dto.monitoringevent.MonitoringEventResponse;
import com.traceflow.traceflow.dto.monitoringevent.MonitoringMetricsResponse;
import com.traceflow.traceflow.dto.visitordevice.VisitorDeviceRequest;
import com.traceflow.traceflow.entity.MonitoringEvent;
import com.traceflow.traceflow.entity.VisitorDevice;
import com.traceflow.traceflow.exception.InvalidMonitoringEventDataException;
import com.traceflow.traceflow.mapper.MonitoringEventMapper;
import com.traceflow.traceflow.repository.MonitoringEventRepository;
import com.traceflow.traceflow.repository.VisitorDeviceRepository;
import com.traceflow.traceflow.service.validations.MonitoringEventValidation;
import com.traceflow.traceflow.service.validations.PaginationUtils;

import jakarta.persistence.criteria.Predicate;

import lombok.RequiredArgsConstructor;

/**
 * Serviço responsável pela listagem e registro de eventos de monitoramento.
 */
@Service
@RequiredArgsConstructor
public class MonitoringEventService {

	private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("createdAt", "occurredAt", "eventType");
	private static final int TOP_PAGES_LIMIT = 10;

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
	 * Lista eventos de monitoramento de forma paginada e filtrada.
	 */
	@Transactional(readOnly = true)
	public PageResponse<MonitoringEventResponse> index(
		Integer page,
		Integer size,
		String sort,
		String eventType,
		UUID visitorDeviceId,
		String sessionId,
		Instant startDate,
		Instant endDate
	) {
		PaginationUtils.validateDateRange(startDate, endDate, InvalidMonitoringEventDataException::new);

		Pageable pageable = PaginationUtils.buildPageable(
			page,
			size,
			sort,
			ALLOWED_SORT_FIELDS,
			"createdAt",
			InvalidMonitoringEventDataException::new
		);

		Specification<MonitoringEvent> specification = buildFilterSpecification(
			eventType,
			visitorDeviceId,
			sessionId,
			startDate,
			endDate
		);

		Page<MonitoringEventResponse> resultPage = monitoringEventRepository.findAll(specification, pageable)
			.map(monitoringEventMapper::toResponse);

		return PageResponse.from(resultPage);
	}

	/**
	 * Retorna métricas agregadas de monitoramento para o período informado.
	 */
	@Transactional(readOnly = true)
	public MonitoringMetricsResponse metrics(Instant startDate, Instant endDate) {
		PaginationUtils.validateDateRange(startDate, endDate, InvalidMonitoringEventDataException::new);

		long totalEvents = monitoringEventRepository.countByPeriod(startDate, endDate);
		long uniqueDevices = monitoringEventRepository.countDistinctDevicesByPeriod(startDate, endDate);
		long uniqueSessions = monitoringEventRepository.countDistinctSessionsByPeriod(startDate, endDate);

		Map<String, Long> eventsByType = new LinkedHashMap<>();

		for (Object[] row : monitoringEventRepository.countGroupedByEventType(startDate, endDate)) {
			eventsByType.put((String) row[0], ((Number) row[1]).longValue());
		}

		List<MonitoringMetricsResponse.TopPageMetric> topPages = monitoringEventRepository
			.findTopPagesByPeriod(startDate, endDate, PageRequest.of(0, TOP_PAGES_LIMIT))
			.stream()
			.map(row -> new MonitoringMetricsResponse.TopPageMetric(
				(String) row[0],
				((Number) row[1]).longValue()
			))
			.toList();

		return new MonitoringMetricsResponse(
			totalEvents,
			uniqueDevices,
			uniqueSessions,
			eventsByType,
			topPages
		);
	}

	private Specification<MonitoringEvent> buildFilterSpecification(
		String eventType,
		UUID visitorDeviceId,
		String sessionId,
		Instant startDate,
		Instant endDate
	) {
		return (root, query, cb) -> {
			List<Predicate> predicates = new ArrayList<>();
			String normalizedEventType = normalizeText(eventType);
			String normalizedSessionId = normalizeText(sessionId);

			if (normalizedEventType != null) {
				predicates.add(cb.equal(root.get("eventType"), normalizedEventType));
			}

			if (visitorDeviceId != null) {
				predicates.add(cb.equal(root.get("visitorDeviceId"), visitorDeviceId));
			}

			if (normalizedSessionId != null) {
				predicates.add(cb.equal(root.get("sessionId"), normalizedSessionId));
			}

			if (startDate != null) {
				predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), startDate));
			}

			if (endDate != null) {
				predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), endDate));
			}

			return cb.and(predicates.toArray(new Predicate[0]));
		};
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
