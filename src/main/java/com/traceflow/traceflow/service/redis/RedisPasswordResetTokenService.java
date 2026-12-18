package com.traceflow.traceflow.service.redis;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.Optional;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.traceflow.traceflow.service.interfaces.PasswordResetTokenService;

import lombok.RequiredArgsConstructor;

/**
 * Implementação em Redis para tokens temporários de uso único de recuperação de senha.
 */
@Service
@RequiredArgsConstructor
public class RedisPasswordResetTokenService implements PasswordResetTokenService {

	private static final String KEY_PREFIX = "auth:password-reset:";
	private static final int TOKEN_BYTE_LENGTH = 32;

	private final StringRedisTemplate redisTemplate;
	private final SecureRandom secureRandom = new SecureRandom();

	@Override
	public String createToken(String email, Duration ttl) {
		byte[] randomBytes = new byte[TOKEN_BYTE_LENGTH];
		secureRandom.nextBytes(randomBytes);

		String token = Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
		redisTemplate.opsForValue().set(KEY_PREFIX + token, email.trim(), ttl);

		return token;
	}

	@Override
	public Optional<String> consumeToken(String token) {
		if (token == null || token.isBlank()) {
			return Optional.empty();
		}

		String email = redisTemplate.opsForValue().getAndDelete(KEY_PREFIX + token.trim());

		if (email == null || email.isBlank()) {
			return Optional.empty();
		}

		return Optional.of(email);
	}
}
