package com.traceflow.traceflow.service;

import jakarta.servlet.http.HttpServletRequest;

/**
 * Utilitário responsável por extrair e normalizar o endereço IP real do cliente a partir da requisição HTTP.
 */
public final class ClientIpExtractor {

	private static final int MAX_IP_LENGTH = 45;
	private static final String HEADER_X_FORWARDED_FOR = "X-Forwarded-For";
	private static final String HEADER_X_REAL_IP = "X-Real-IP";

	private ClientIpExtractor() {}

	/**
	 * Extrai o IP real do cliente priorizando {@code X-Forwarded-For}, depois {@code X-Real-IP}
	 * e por fim {@link HttpServletRequest#getRemoteAddr()}.
	 */
	public static String extract(HttpServletRequest request) {
		if (request == null) {
			return null;
		}

		String forwardedFor = extractFirstForwardedIp(request.getHeader(HEADER_X_FORWARDED_FOR));

		if (forwardedFor != null) {
			return forwardedFor;
		}

		String realIp = normalizeIp(request.getHeader(HEADER_X_REAL_IP));

		if (realIp != null) {
			return realIp;
		}

		return normalizeIp(request.getRemoteAddr());
	}

	private static String extractFirstForwardedIp(String headerValue) {
		if (headerValue == null || headerValue.isBlank()) {
			return null;
		}

		String[] candidates = headerValue.split(",");

		for (String candidate : candidates) {
			String normalized = normalizeIp(candidate);

			if (normalized != null) {
				return normalized;
			}
		}

		return null;
	}

	private static String normalizeIp(String rawIp) {
		if (rawIp == null) {
			return null;
		}

		String trimmed = rawIp.trim();

		if (trimmed.isEmpty() || "unknown".equalsIgnoreCase(trimmed)) {
			return null;
		}

		if (trimmed.length() > MAX_IP_LENGTH) {
			return trimmed.substring(0, MAX_IP_LENGTH);
		}

		return trimmed;
	}
}
