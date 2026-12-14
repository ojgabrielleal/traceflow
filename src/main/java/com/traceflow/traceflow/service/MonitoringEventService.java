package com.traceflow.traceflow.service;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.traceflow.traceflow.dto.monitoringevent.MonitoringEventRequest;
import com.traceflow.traceflow.dto.monitoringevent.MonitoringEventResponse;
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
		monitoringEventValidation.validateRequest(request);

		UUID visitorDeviceId = resolveVisitorDeviceId(request);
		MonitoringEvent event = monitoringEventMapper.toEntity(request, visitorDeviceId);
		MonitoringEvent saved = monitoringEventRepository.save(event);

		return monitoringEventMapper.toResponse(saved);
	}

	private UUID resolveVisitorDeviceId(MonitoringEventRequest request) {
		if (request.visitorDevice() != null) {
			VisitorDevice device = visitorDeviceService.registerOrUpdate(request.visitorDevice());
			return device.getUuid();
		}

		return visitorDeviceRepository.findByUuid(request.visitorDeviceId())
			.map(VisitorDevice::getUuid)
			.orElseThrow(() -> new InvalidMonitoringEventDataException("Dispositivo visitante não encontrado para o UUID informado"));
	}
}
