package com.traceflow.traceflow.mapper;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.traceflow.traceflow.dto.monitoringevent.MonitoringEventRequest;
import com.traceflow.traceflow.dto.monitoringevent.MonitoringEventResponse;
import com.traceflow.traceflow.entity.MonitoringEvent;
import com.traceflow.traceflow.exception.InvalidMonitoringEventDataException;

/**
 * Mapper responsável por centralizar as conversões entre {@link MonitoringEvent} e seus DTOs.
 */
@Component
public class MonitoringEventMapper {

	/**
	 * Constrói uma nova entidade {@link MonitoringEvent} a partir de {@link MonitoringEventRequest}
	 * e do {@code visitorDeviceId} resolvido.
	 */
	public MonitoringEvent toEntity(MonitoringEventRequest request, UUID visitorDeviceId) {
		if (request == null) {
			throw new InvalidMonitoringEventDataException("Payload de evento de monitoramento é obrigatório");
		}

		return MonitoringEvent.builder()
			.visitorDeviceId(visitorDeviceId)
			.sessionId(trimOrNull(request.sessionId()))
			.eventType(request.eventType().trim())
			.pageUrl(request.pageUrl())
			.referrer(request.referrer())
			.ipAddress(trimOrNull(request.ipAddress()))
			.location(request.location())
			.requestData(request.requestData())
			.occurredAt(request.occurredAt())
			.createdAt(Instant.now())
			.build();
	}

	/**
	 * Converte uma entidade {@link MonitoringEvent} para {@link MonitoringEventResponse}.
	 */
	public MonitoringEventResponse toResponse(MonitoringEvent event) {
		if (event == null) {
			throw new InvalidMonitoringEventDataException("Entidade de evento de monitoramento é obrigatória");
		}

		return new MonitoringEventResponse(
			event.getUuid(),
			event.getVisitorDeviceId(),
			event.getSessionId(),
			event.getEventType(),
			event.getPageUrl(),
			event.getReferrer(),
			event.getIpAddress(),
			event.getLocation(),
			event.getRequestData(),
			event.getOccurredAt(),
			event.getCreatedAt()
		);
	}

	private String trimOrNull(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}

		return value.trim();
	}
}
