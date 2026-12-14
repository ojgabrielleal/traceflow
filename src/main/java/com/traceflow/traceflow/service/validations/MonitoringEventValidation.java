package com.traceflow.traceflow.service.validations;

import org.springframework.stereotype.Component;

import com.traceflow.traceflow.dto.monitoringevent.MonitoringEventRequest;
import com.traceflow.traceflow.exception.InvalidMonitoringEventDataException;

/**
 * Componente responsável pelas validações de {@code MonitoringEvent}.
 */
@Component
public class MonitoringEventValidation {

	public void validateRequest(MonitoringEventRequest request) {
		if (request == null) {
			throw new InvalidMonitoringEventDataException("Payload de evento de monitoramento é obrigatório");
		}

		if (request.visitorDeviceId() == null && request.visitorDevice() == null) {
			throw new InvalidMonitoringEventDataException("visitorDeviceId ou visitorDevice é obrigatório");
		}

		if (request.eventType() == null || request.eventType().isBlank()) {
			throw new InvalidMonitoringEventDataException("eventType é obrigatório");
		}
	}
}
