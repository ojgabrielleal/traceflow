package com.traceflow.traceflow.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.traceflow.traceflow.dto.action.CreateMonitoredActionRequest;
import com.traceflow.traceflow.dto.action.MonitoredActionResponse;
import com.traceflow.traceflow.dto.action.SdkMonitoredActionResponse;
import com.traceflow.traceflow.dto.action.UpdateMonitoredActionRequest;
import com.traceflow.traceflow.entity.ApiKey;
import com.traceflow.traceflow.entity.MonitoredAction;
import com.traceflow.traceflow.mapper.MonitoredActionMapper;
import com.traceflow.traceflow.repository.ApiKeyRepository;
import com.traceflow.traceflow.repository.MonitoredActionRepository;

import lombok.RequiredArgsConstructor;

/**
 * Regras de negócio para configuração e consulta de ações monitoradas pelo painel.
 */
@Service
@RequiredArgsConstructor
public class MonitoredActionService {

	private final MonitoredActionRepository monitoredActionRepository;
	private final ApiKeyRepository apiKeyRepository;
	private final MonitoredActionMapper monitoredActionMapper;

	@Transactional
	public MonitoredActionResponse create(CreateMonitoredActionRequest request) {
		apiKeyRepository.findByUuid(request.apiKeyId())
			.orElseThrow(() -> new IllegalArgumentException("API Key não encontrada"));

		MonitoredAction action = MonitoredAction.builder()
			.apiKeyId(request.apiKeyId())
			.name(request.name().trim())
			.triggerType(request.triggerType().trim().toLowerCase())
			.selector(request.selector().trim())
			.urlPattern(normalizeBlank(request.urlPattern()))
			.active(request.active() == null || request.active())
			.build();

		MonitoredAction saved = monitoredActionRepository.save(action);

		return monitoredActionMapper.toResponse(saved);
	}

	@Transactional(readOnly = true)
	public Page<MonitoredActionResponse> list(UUID apiKeyId, Pageable pageable) {
		Page<MonitoredAction> page;

		if (apiKeyId != null) {
			page = monitoredActionRepository.findByApiKeyIdOrderByCreatedAtDesc(apiKeyId, pageable);
		} else {
			page = monitoredActionRepository.findAllByOrderByCreatedAtDesc(pageable);
		}

		return page.map(monitoredActionMapper::toResponse);
	}

	@Transactional(readOnly = true)
	public Optional<MonitoredActionResponse> findByUuid(UUID uuid) {
		return monitoredActionRepository.findByUuid(uuid)
			.map(monitoredActionMapper::toResponse);
	}

	@Transactional
	public Optional<MonitoredActionResponse> update(UUID uuid, UpdateMonitoredActionRequest request) {
		return monitoredActionRepository.findByUuid(uuid)
			.map(action -> {
				action.setName(request.name().trim());
				action.setTriggerType(request.triggerType().trim().toLowerCase());
				action.setSelector(request.selector().trim());
				action.setUrlPattern(normalizeBlank(request.urlPattern()));

				if (request.active() != null) {
					action.setActive(request.active());
				}

				MonitoredAction saved = monitoredActionRepository.save(action);

				return monitoredActionMapper.toResponse(saved);
			});
	}

	@Transactional
	public Optional<MonitoredActionResponse> updateActive(UUID uuid, boolean active) {
		return monitoredActionRepository.findByUuid(uuid)
			.map(action -> {
				action.setActive(active);
				MonitoredAction saved = monitoredActionRepository.save(action);

				return monitoredActionMapper.toResponse(saved);
			});
	}

	@Transactional
	public boolean delete(UUID uuid) {
		Optional<MonitoredAction> found = monitoredActionRepository.findByUuid(uuid);

		if (found.isEmpty()) {
			return false;
		}

		monitoredActionRepository.delete(found.get());
		return true;
	}

	@Transactional(readOnly = true)
	public Optional<List<SdkMonitoredActionResponse>> listActiveForSdk(String rawApiKey) {
		if (rawApiKey == null || rawApiKey.isBlank()) {
			return Optional.empty();
		}

		String keyHash = ApiKeyService.hashKey(rawApiKey.trim());
		Optional<ApiKey> apiKey = apiKeyRepository.findByKeyHashAndActiveTrue(keyHash);

		if (apiKey.isEmpty()) {
			return Optional.empty();
		}

		List<SdkMonitoredActionResponse> actions = monitoredActionRepository
			.findByApiKeyIdAndActiveTrueOrderByCreatedAtAsc(apiKey.get().getUuid())
			.stream()
			.map(monitoredActionMapper::toSdkResponse)
			.toList();

		return Optional.of(actions);
	}

	private String normalizeBlank(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}

		return value.trim();
	}
}
