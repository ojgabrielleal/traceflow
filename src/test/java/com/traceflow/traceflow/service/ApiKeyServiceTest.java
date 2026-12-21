package com.traceflow.traceflow.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.traceflow.traceflow.dto.apikey.ApiKeyResponse;
import com.traceflow.traceflow.dto.apikey.CreatedApiKeyResponse;
import com.traceflow.traceflow.entity.ApiKey;
import com.traceflow.traceflow.repository.ApiKeyRepository;

@ExtendWith(MockitoExtension.class)
class ApiKeyServiceTest {

	@Mock
	private ApiKeyRepository apiKeyRepository;

	@InjectMocks
	private ApiKeyService apiKeyService;

	@Test
	void create_shouldGeneratePrefixedKeyPersistHashAndReturnRawKey() {
		UUID userId = UUID.randomUUID();
		UUID keyUuid = UUID.randomUUID();
		Instant createdAt = Instant.now();

		when(apiKeyRepository.save(any(ApiKey.class))).thenAnswer(invocation -> {
			ApiKey toSave = invocation.getArgument(0);
			toSave.setUuid(keyUuid);
			toSave.setCreatedAt(createdAt);
			return toSave;
		});

		CreatedApiKeyResponse response = apiKeyService.create("  Site Principal  ", userId);

		ArgumentCaptor<ApiKey> captor = ArgumentCaptor.forClass(ApiKey.class);
		verify(apiKeyRepository).save(captor.capture());

		ApiKey saved = captor.getValue();
		assertEquals("Site Principal", saved.getName());
		assertEquals(userId, saved.getUserId());
		assertTrue(saved.isActive());
		assertNotNull(response.apiKey());
		assertTrue(response.apiKey().startsWith("tf_"));
		assertEquals(saved.getKeyHash(), ApiKeyService.hashKey(response.apiKey()));
		assertEquals(keyUuid, response.uuid());
		assertEquals(createdAt, response.createdAt());
	}

	@Test
	void listAll_shouldMapEntitiesToResponses() {
		UUID keyUuid = UUID.randomUUID();
		Instant createdAt = Instant.now();
		ApiKey entity = ApiKey.builder()
			.uuid(keyUuid)
			.name("App Mobile")
			.keyPrefix("tf_12345678")
			.keyHash("hash")
			.active(true)
			.createdAt(createdAt)
			.build();

		when(apiKeyRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(entity));

		List<ApiKeyResponse> responses = apiKeyService.listAll();

		assertEquals(1, responses.size());
		ApiKeyResponse item = responses.getFirst();
		assertEquals(keyUuid, item.uuid());
		assertEquals("App Mobile", item.name());
		assertEquals("tf_12345678", item.keyPrefix());
		assertTrue(item.active());
		assertEquals(createdAt, item.createdAt());
	}

	@Test
	void revoke_shouldDeactivateExistingKeyAndReturnTrue() {
		UUID keyUuid = UUID.randomUUID();
		ApiKey existing = ApiKey.builder()
			.uuid(keyUuid)
			.name("Key antiga")
			.active(true)
			.build();

		when(apiKeyRepository.findByUuid(keyUuid)).thenReturn(Optional.of(existing));

		boolean revoked = apiKeyService.revoke(keyUuid);

		assertTrue(revoked);
		assertFalse(existing.isActive());
		assertNotNull(existing.getRevokedAt());
		verify(apiKeyRepository).save(existing);
	}

	@Test
	void revoke_shouldReturnFalseWhenKeyDoesNotExist() {
		UUID keyUuid = UUID.randomUUID();
		when(apiKeyRepository.findByUuid(keyUuid)).thenReturn(Optional.empty());

		assertFalse(apiKeyService.revoke(keyUuid));
	}

	@Test
	void isValidActiveKey_shouldReturnFalseForBlankOrNullKey() {
		assertFalse(apiKeyService.isValidActiveKey(null));
		assertFalse(apiKeyService.isValidActiveKey("   "));
	}

	@Test
	void isValidActiveKey_shouldHashTrimmedKeyAndQueryActiveKeys() {
		String rawKey = "  tf_secret_key  ";
		String expectedHash = ApiKeyService.hashKey("tf_secret_key");

		when(apiKeyRepository.findByKeyHashAndActiveTrue(expectedHash))
			.thenReturn(Optional.of(ApiKey.builder().active(true).build()));

		assertTrue(apiKeyService.isValidActiveKey(rawKey));
		verify(apiKeyRepository).findByKeyHashAndActiveTrue(expectedHash);
	}
}
