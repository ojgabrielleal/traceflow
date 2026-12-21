package com.traceflow.traceflow.config;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.traceflow.traceflow.dto.ErrorResponse;
import com.traceflow.traceflow.service.ApiKeyService;
import com.traceflow.traceflow.service.ClientIpExtractor;
import com.traceflow.traceflow.service.interfaces.MonitoringRateLimiterService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Filtro HTTP que protege a ingestão pública {@code POST /api/monitoring-events}
 * com validação de {@code X-API-Key} e controle de taxa (rate limiting).
 */
@Component
public class MonitoringIngestionFilter extends OncePerRequestFilter {

	public static final String API_KEY_HEADER = "X-API-Key";
	private static final String MONITORING_EVENTS_PATH = "/api/monitoring-events";

	private final ObjectProvider<MonitoringRateLimiterService> rateLimiterProvider;
	private final ObjectProvider<ApiKeyService> apiKeyServiceProvider;
	private final ObjectMapper objectMapper;
	private final Set<String> allowedApiKeys;

	public MonitoringIngestionFilter(
		ObjectProvider<MonitoringRateLimiterService> rateLimiterProvider,
		ObjectProvider<ApiKeyService> apiKeyServiceProvider,
		@Value("${monitoring.ingestion.api-keys:dev-monitoring-api-key}") List<String> configuredApiKeys
	) {
		this.rateLimiterProvider = rateLimiterProvider;
		this.apiKeyServiceProvider = apiKeyServiceProvider;
		this.objectMapper = new ObjectMapper();
		this.allowedApiKeys = configuredApiKeys == null
			? Set.of()
			: configuredApiKeys.stream()
				.filter(key -> key != null && !key.isBlank())
				.map(String::trim)
				.collect(Collectors.toUnmodifiableSet());
	}

	@Override
	protected boolean shouldNotFilter(HttpServletRequest request) {
		return !HttpMethod.POST.matches(request.getMethod())
			|| !MONITORING_EVENTS_PATH.equals(request.getServletPath());
	}

	@Override
	protected void doFilterInternal(
		HttpServletRequest request,
		HttpServletResponse response,
		FilterChain filterChain
	) throws ServletException, IOException {
		String apiKey = request.getHeader(API_KEY_HEADER);

		if (!isAuthorizedApiKey(apiKey)) {
			writeErrorResponse(response, HttpStatus.UNAUTHORIZED, "API Key ausente ou inválida");
			return;
		}

		MonitoringRateLimiterService rateLimiter = rateLimiterProvider.getIfAvailable();

		if (rateLimiter != null) {
			String clientIp = ClientIpExtractor.extract(request);
			String rateLimitKey = clientIp != null ? clientIp : "unknown";

			if (!rateLimiter.isAllowed(rateLimitKey)) {
				writeErrorResponse(response, HttpStatus.TOO_MANY_REQUESTS, "Limite de requisições excedido");
				return;
			}
		}

		filterChain.doFilter(request, response);
	}

	private boolean isAuthorizedApiKey(String apiKey) {
		if (apiKey == null || apiKey.isBlank()) {
			return false;
		}

		String trimmed = apiKey.trim();

		if (allowedApiKeys.contains(trimmed)) {
			return true;
		}

		ApiKeyService apiKeyService = apiKeyServiceProvider.getIfAvailable();

		return apiKeyService != null && apiKeyService.isValidActiveKey(trimmed);
	}

	private void writeErrorResponse(HttpServletResponse response, HttpStatus status, String message) throws IOException {
		ErrorResponse errorResponse = new ErrorResponse(
			status.value(),
			status.getReasonPhrase(),
			message
		);

		response.setStatus(status.value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setCharacterEncoding("UTF-8");
		response.getWriter().write(objectMapper.writeValueAsString(errorResponse));
	}
}
