package com.traceflow.traceflow.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.traceflow.traceflow.dto.visitordevice.VisitorDeviceRegisterRequest;
import com.traceflow.traceflow.entity.VisitorDevice;
import com.traceflow.traceflow.mapper.VisitorDeviceMapper;
import com.traceflow.traceflow.repository.VisitorDeviceRepository;
import com.traceflow.traceflow.service.validation.VisitorDeviceValidation;

import lombok.RequiredArgsConstructor;

/**
 * Serviço responsável pelo registro e atualização de dispositivos visitantes.
 */
@Service
@RequiredArgsConstructor
public class VisitorDeviceService {

	private final VisitorDeviceRepository visitorDeviceRepository;
	private final VisitorDeviceValidation visitorDeviceValidation;
	private final VisitorDeviceMapper visitorDeviceMapper;

	/**
	 * Registra um novo dispositivo visitante ou atualiza os metadados caso o {@code deviceToken} já exista.
	 */
	@Transactional
	public VisitorDevice registerOrUpdate(VisitorDeviceRegisterRequest request) {
		String normalizedToken = visitorDeviceValidation.validateAndNormalizeToken(request.deviceToken());

		VisitorDevice device = visitorDeviceRepository.findByDeviceToken(normalizedToken)
				.map(existing -> visitorDeviceMapper.toEntity(request, existing))
				.orElseGet(() -> visitorDeviceMapper.toEntity(request));

		return visitorDeviceRepository.save(device);
	}
}
