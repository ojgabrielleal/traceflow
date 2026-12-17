package com.traceflow.traceflow.service.redis;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import com.traceflow.traceflow.service.interfaces.MonitoringRateLimiterService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Implementação em Redis de rate limiting por janela fixa para ingestão de eventos de monitoramento.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RedisMonitoringRateLimiterService implements MonitoringRateLimiterService {

	private static final String KEY_PREFIX = "monitoring:ratelimit:";

	private final StringRedisTemplate redisTemplate;

	@Value("${monitoring.ingestion.rate-limit.max-requests:60}")
	private long maxRequests;

	@Value("${monitoring.ingestion.rate-limit.window-seconds:60}")
	private long windowSeconds;

	@Override
	public boolean isAllowed(String clientKey) {
		if (clientKey == null || clientKey.isBlank() || maxRequests <= 0) {
			return true;
		}

		String redisKey = KEY_PREFIX + clientKey.trim();

		try {
			Long currentCount = redisTemplate.opsForValue().increment(redisKey);

			if (currentCount != null && currentCount == 1L) {
				redisTemplate.expire(redisKey, Duration.ofSeconds(Math.max(1L, windowSeconds)));
			}

			return currentCount == null || currentCount <= maxRequests;
		} catch (Exception ex) {
			log.warn("Falha ao consultar Redis para rate limiting de monitoramento (fail-open aplicado): {}", ex.getMessage());
			return true;
		}
	}
}
