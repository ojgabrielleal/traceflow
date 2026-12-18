package com.traceflow.traceflow.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.traceflow.traceflow.dto.PageResponse;
import com.traceflow.traceflow.dto.visitordevice.VisitorDeviceRequest;
import com.traceflow.traceflow.dto.visitordevice.VisitorDeviceResponse;
import com.traceflow.traceflow.entity.VisitorDevice;
import com.traceflow.traceflow.exception.InvalidVisitorDeviceDataException;
import com.traceflow.traceflow.exception.VisitorDeviceNotFoundException;
import com.traceflow.traceflow.mapper.VisitorDeviceMapper;
import com.traceflow.traceflow.repository.VisitorDeviceRepository;
import com.traceflow.traceflow.service.validations.PaginationUtils;
import com.traceflow.traceflow.service.validations.VisitorDeviceValidation;

import jakarta.persistence.criteria.Predicate;

import lombok.RequiredArgsConstructor;

/**
 * Serviço responsável pelo registro e atualização de dispositivos visitantes.
 */
@Service
@RequiredArgsConstructor
public class VisitorDeviceService {

	private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("lastSeenAt", "firstSeenAt", "deviceToken");

	private final VisitorDeviceRepository visitorDeviceRepository;
	private final VisitorDeviceValidation visitorDeviceValidation;
	private final VisitorDeviceMapper visitorDeviceMapper;

	/**
	 * Registra um novo dispositivo visitante ou atualiza os metadados caso o {@code deviceToken} já exista.
	 */
	@Transactional
	public VisitorDevice registerOrUpdate(VisitorDeviceRequest request) {
		String normalizedToken = visitorDeviceValidation.validateAndNormalizeToken(request.deviceToken());

		VisitorDevice device = visitorDeviceRepository.findByDeviceToken(normalizedToken)
				.map(existing -> visitorDeviceMapper.toEntity(request, existing))
				.orElseGet(() -> visitorDeviceMapper.toEntity(request));

		return visitorDeviceRepository.save(device);
	}

	/**
	 * Lista dispositivos visitantes de forma paginada com filtros opcionais.
	 */
	@Transactional(readOnly = true)
	public PageResponse<VisitorDeviceResponse> index(
		Integer page,
		Integer size,
		String sort,
		UUID userId,
		String deviceToken
	) {
		Pageable pageable = PaginationUtils.buildPageable(
			page,
			size,
			sort,
			ALLOWED_SORT_FIELDS,
			"lastSeenAt",
			InvalidVisitorDeviceDataException::new
		);

		Specification<VisitorDevice> specification = buildFilterSpecification(userId, deviceToken);

		Page<VisitorDeviceResponse> resultPage = visitorDeviceRepository.findAll(specification, pageable)
			.map(visitorDeviceMapper::toResponse);

		return PageResponse.from(resultPage);
	}

	/**
	 * Busca um dispositivo visitante pelo UUID.
	 */
	@Transactional(readOnly = true)
	public VisitorDeviceResponse show(UUID uuid) {
		if (uuid == null) {
			throw new InvalidVisitorDeviceDataException("UUID do dispositivo visitante é obrigatório");
		}

		VisitorDevice device = visitorDeviceRepository.findByUuid(uuid)
			.orElseThrow(() -> new VisitorDeviceNotFoundException(uuid));

		return visitorDeviceMapper.toResponse(device);
	}

	private Specification<VisitorDevice> buildFilterSpecification(UUID userId, String deviceToken) {
		return (root, query, cb) -> {
			List<Predicate> predicates = new ArrayList<>();

			if (userId != null) {
				predicates.add(cb.equal(root.get("userId"), userId));
			}

			if (deviceToken != null && !deviceToken.isBlank()) {
				predicates.add(cb.equal(root.get("deviceToken"), deviceToken.trim()));
			}

			return cb.and(predicates.toArray(new Predicate[0]));
		};
	}
}
