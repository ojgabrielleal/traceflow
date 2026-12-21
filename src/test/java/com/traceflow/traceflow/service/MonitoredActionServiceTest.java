package com.traceflow.traceflow.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.traceflow.traceflow.dto.action.CreateMonitoredActionRequest;
import com.traceflow.traceflow.dto.action.MonitoredActionResponse;
import com.traceflow.traceflow.dto.action.SdkMonitoredActionResponse;
import com.traceflow.traceflow.dto.action.UpdateMonitoredActionRequest;
import com.traceflow.traceflow.entity.ApiKey;
import com.traceflow.traceflow.entity.MonitoredAction;
import com.traceflow.traceflow.mapper.MonitoredActionMapper;
import com.traceflow.traceflow.repository.ApiKeyRepository;
import com.traceflow.traceflow.repository.MonitoredActionRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MonitoredActionServiceTest {

	@Mock
	private MonitoredActionRepository monitoredActionRepository;

	@Mock
	private ApiKeyRepository apiKeyRepository;

	@Mock
	private MonitoredActionMapper monitoredActionMapper;

	@InjectMocks
	private MonitoredActionService monitoredActionService;

	@Test
	void shouldCreateMonitoredActionWhenApiKeyExists() {
		UUID apiKeyId = UUID.randomUUID();
		UUID actionUuid = UUID.randomUUID();
		CreateMonitoredActionRequest request = new CreateMonitoredActionRequest(
			apiKeyId,
			"Botão Comprar",
			"CLICK",
			"#btn-comprar",
			"/checkout",
			null
		);
		ApiKey apiKey = ApiKey.builder().uuid(apiKeyId).active(true).build();
		MonitoredAction saved = MonitoredAction.builder()
			.uuid(actionUuid)
			.apiKeyId(apiKeyId)
			.name("Botão Comprar")
			.triggerType("click")
			.selector("#btn-comprar")
			.urlPattern("/checkout")
			.active(true)
			.build();
		MonitoredActionResponse expected = new MonitoredActionResponse(
			actionUuid,
			apiKeyId,
			"Botão Comprar",
			"click",
			"#btn-comprar",
			"/checkout",
			true,
			null,
			null
		);

		when(apiKeyRepository.findByUuid(apiKeyId))
			.thenReturn(Optional.of(apiKey));
		when(monitoredActionRepository.save(any(MonitoredAction.class)))
			.thenReturn(saved);
		when(monitoredActionMapper.toResponse(saved))
			.thenReturn(expected);

		MonitoredActionResponse actual = monitoredActionService.create(request);

		assertEquals(expected, actual);
		verify(monitoredActionRepository).save(any(MonitoredAction.class));
	}

	@Test
	void shouldThrowWhenCreatingActionWithUnknownApiKey() {
		UUID apiKeyId = UUID.randomUUID();
		CreateMonitoredActionRequest request = new CreateMonitoredActionRequest(
			apiKeyId,
			"Botão Comprar",
			"click",
			"#btn-comprar",
			null,
			true
		);

		when(apiKeyRepository.findByUuid(apiKeyId))
			.thenReturn(Optional.empty());

		assertThrows(IllegalArgumentException.class, () -> monitoredActionService.create(request));
	}

	@Test
	void shouldUpdateExistingAction() {
		UUID actionUuid = UUID.randomUUID();
		UUID apiKeyId = UUID.randomUUID();
		MonitoredAction existing = MonitoredAction.builder()
			.uuid(actionUuid)
			.apiKeyId(apiKeyId)
			.name("Antigo")
			.triggerType("click")
			.selector("#old")
			.active(true)
			.build();
		UpdateMonitoredActionRequest request = new UpdateMonitoredActionRequest(
			"Novo",
			"click",
			"#new",
			"/home",
			false
		);
		MonitoredActionResponse expected = new MonitoredActionResponse(
			actionUuid,
			apiKeyId,
			"Novo",
			"click",
			"#new",
			"/home",
			false,
			null,
			null
		);

		when(monitoredActionRepository.findByUuid(actionUuid))
			.thenReturn(Optional.of(existing));
		when(monitoredActionRepository.save(existing))
			.thenReturn(existing);
		when(monitoredActionMapper.toResponse(existing))
			.thenReturn(expected);

		Optional<MonitoredActionResponse> actual = monitoredActionService.update(actionUuid, request);

		assertTrue(actual.isPresent());
		assertEquals("Novo", actual.get().name());
		assertFalse(actual.get().active());
	}

	@Test
	void shouldReturnActiveActionsForValidSdkApiKey() {
		String rawKey = "tf_secret_key";
		String keyHash = ApiKeyService.hashKey(rawKey);
		UUID apiKeyId = UUID.randomUUID();
		UUID actionUuid = UUID.randomUUID();
		ApiKey apiKey = ApiKey.builder().uuid(apiKeyId).active(true).build();
		MonitoredAction action = MonitoredAction.builder()
			.uuid(actionUuid)
			.apiKeyId(apiKeyId)
			.name("Botão X")
			.triggerType("click")
			.selector("#btn-x")
			.active(true)
			.build();
		SdkMonitoredActionResponse sdkResponse = new SdkMonitoredActionResponse(
			actionUuid,
			"Botão X",
			"click",
			"#btn-x",
			null
		);

		when(apiKeyRepository.findByKeyHashAndActiveTrue(keyHash))
			.thenReturn(Optional.of(apiKey));
		when(monitoredActionRepository.findByApiKeyIdAndActiveTrueOrderByCreatedAtAsc(apiKeyId))
			.thenReturn(List.of(action));
		when(monitoredActionMapper.toSdkResponse(action))
			.thenReturn(sdkResponse);

		Optional<List<SdkMonitoredActionResponse>> actual = monitoredActionService.listActiveForSdk(rawKey);

		assertTrue(actual.isPresent());
		assertEquals(1, actual.get().size());
		assertEquals("#btn-x", actual.get().get(0).selector());
	}

	@Test
	void shouldReturnEmptyWhenSdkApiKeyIsMissing() {
		Optional<List<SdkMonitoredActionResponse>> actual = monitoredActionService.listActiveForSdk("   ");

		assertTrue(actual.isEmpty());
	}
}
