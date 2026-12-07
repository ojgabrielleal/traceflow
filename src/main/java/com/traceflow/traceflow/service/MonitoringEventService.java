package com.traceflow.traceflow.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.traceflow.traceflow.dto.monitoringevent.MonitoringEventRequest;
import com.traceflow.traceflow.entity.MonitoringEvent;
import com.traceflow.traceflow.mapper.MonitoringEventMapper;
import com.traceflow.traceflow.repository.MonitoringEventRepository;
import com.traceflow.traceflow.service.validation.MonitoringEventValidation;

import lombok.RequiredArgsConstructor;

/**
 * Serviço responsável pelo registro de eventos de monitoramento.
 */
@Service
@RequiredArgsConstructor
public class MonitoringEventService {

	private final MonitoringEventRepository monitoringEventRepository;
	private final MonitoringEventValidation monitoringEventValidation;
	private final MonitoringEventMapper monitoringEventMapper;

	/**
	 * Registra um novo evento de monitoramento vinculado a um dispositivo visitante.
	 */
	@Transactional
	public MonitoringEvent register(MonitoringEventRequest request) {
		monitoringEventValidation.validateRequest(request);

		MonitoringEvent event = monitoringEventMapper.toEntity(request);
		return monitoringEventRepository.save(event);
	}
}
