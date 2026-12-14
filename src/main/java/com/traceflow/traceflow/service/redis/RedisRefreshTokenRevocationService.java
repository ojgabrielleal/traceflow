package com.traceflow.traceflow.service.redis;

import java.time.Duration;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.traceflow.traceflow.service.interfaces.RefreshTokenRevocationService;

import lombok.RequiredArgsConstructor;

/**
 * Implementação em Redis para controle de refresh tokens revogados.
 */
@Service
@RequiredArgsConstructor
public class RedisRefreshTokenRevocationService implements RefreshTokenRevocationService {

	private static final String KEY_PREFIX = "auth:revoked:refresh:";

	private final StringRedisTemplate redisTemplate;

	@Override
	public void revoke(String refreshToken, Duration ttl) {
		if (refreshToken == null || refreshToken.isBlank() || ttl == null || ttl.isNegative() || ttl.isZero()) {
			return;
		}

		redisTemplate.opsForValue().set(KEY_PREFIX + refreshToken, "revoked", ttl);
	}

	@Override
	public boolean isRevoked(String refreshToken) {
		if (refreshToken == null || refreshToken.isBlank()) {
			return false;
		}

		return Boolean.TRUE.equals(redisTemplate.hasKey(KEY_PREFIX + refreshToken));
	}
}
