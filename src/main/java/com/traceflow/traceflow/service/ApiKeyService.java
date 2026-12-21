package com.traceflow.traceflow.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.traceflow.traceflow.dto.apikey.ApiKeyResponse;
import com.traceflow.traceflow.dto.apikey.CreatedApiKeyResponse;
import com.traceflow.traceflow.entity.ApiKey;
import com.traceflow.traceflow.repository.ApiKeyRepository;

import lombok.RequiredArgsConstructor;

/**
 * Regras de negócio para geração, listagem, revogação e validação de API Keys.
 */
@Service
@RequiredArgsConstructor
public class ApiKeyService {

	private static final String KEY_PREFIX = "tf_";
	private static final int SECRET_BYTES = 24;
	private static final int DISPLAY_PREFIX_LENGTH = 11;

	private final ApiKeyRepository apiKeyRepository;
	private final SecureRandom secureRandom = new SecureRandom();

	@Transactional
	public CreatedApiKeyResponse create(String name, UUID userId) {
		String rawKey = generateRawKey();
		String keyPrefix = rawKey.substring(0, Math.min(DISPLAY_PREFIX_LENGTH, rawKey.length()));
		String keyHash = hashKey(rawKey);

		ApiKey entity = ApiKey.builder()
			.name(name.trim())
			.keyPrefix(keyPrefix)
			.keyHash(keyHash)
			.userId(userId)
			.active(true)
			.build();

		ApiKey saved = apiKeyRepository.save(entity);

		return new CreatedApiKeyResponse(
			saved.getUuid(),
			saved.getName(),
			saved.getKeyPrefix(),
			rawKey,
			saved.isActive(),
			saved.getCreatedAt()
		);
	}

	@Transactional(readOnly = true)
	public List<ApiKeyResponse> listAll() {
		return apiKeyRepository.findAllByOrderByCreatedAtDesc()
			.stream()
			.map(this::toResponse)
			.toList();
	}

	@Transactional
	public boolean revoke(UUID uuid) {
		return apiKeyRepository.findByUuid(uuid)
			.map(apiKey -> {
				apiKey.setActive(false);
				apiKey.setRevokedAt(Instant.now());
				apiKeyRepository.save(apiKey);
				return true;
			})
			.orElse(false);
	}

	@Transactional(readOnly = true)
	public boolean isValidActiveKey(String rawKey) {
		if (rawKey == null || rawKey.isBlank()) {
			return false;
		}

		String keyHash = hashKey(rawKey.trim());

		return apiKeyRepository.findByKeyHashAndActiveTrue(keyHash).isPresent();
	}

	public static String hashKey(String rawKey) {
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			byte[] hashBytes = digest.digest(rawKey.getBytes(StandardCharsets.UTF_8));
			return HexFormat.of().formatHex(hashBytes);
		} catch (NoSuchAlgorithmException ex) {
			throw new IllegalStateException("Algoritmo SHA-256 não disponível", ex);
		}
	}

	private String generateRawKey() {
		byte[] bytes = new byte[SECRET_BYTES];
		secureRandom.nextBytes(bytes);
		return KEY_PREFIX + HexFormat.of().formatHex(bytes);
	}

	private ApiKeyResponse toResponse(ApiKey entity) {
		return new ApiKeyResponse(
			entity.getUuid(),
			entity.getName(),
			entity.getKeyPrefix(),
			entity.isActive(),
			entity.getCreatedAt(),
			entity.getRevokedAt()
		);
	}
}
