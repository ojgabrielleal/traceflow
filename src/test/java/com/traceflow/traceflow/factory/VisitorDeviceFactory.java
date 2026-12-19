package com.traceflow.traceflow.factory;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import com.traceflow.traceflow.dto.visitordevice.VisitorDeviceRequest;
import com.traceflow.traceflow.dto.visitordevice.VisitorDeviceResponse;

/**
 * Factory utilitária para criação determinística de DTOs de teste do domínio {@code VisitorDevice}.
 */
public final class VisitorDeviceFactory {

	public static final UUID DEFAULT_UUID = UUID.fromString("11111111-2222-3333-4444-555555555555");
	public static final String DEFAULT_DEVICE_TOKEN = "dev-token-123456";
	public static final String DEFAULT_FINGERPRINT_HASH = "a1b2c3d4e5f60718293a4b5c6d7e8f90";
	public static final String DEFAULT_USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) TraceflowTest/1.0";
	public static final String DEFAULT_LANGUAGE = "pt-BR";
	public static final String DEFAULT_TIMEZONE = "America/Sao_Paulo";
	public static final String DEFAULT_SCREEN_RESOLUTION = "1920x1080";
	public static final String DEFAULT_LAST_IP = "192.168.0.10";
	public static final Map<String, Object> DEFAULT_LAST_LOCATION = Map.of("country", "BR", "city", "São Paulo");
	public static final Instant DEFAULT_FIRST_SEEN_AT = Instant.parse("2026-11-30T10:00:00Z");
	public static final Instant DEFAULT_LAST_SEEN_AT = Instant.parse("2026-11-30T12:00:00Z");

	private VisitorDeviceFactory() {}

	public static VisitorDeviceRequest visitorDeviceRequest() {
		return visitorDeviceRequest(DEFAULT_DEVICE_TOKEN, null);
	}

	public static VisitorDeviceRequest visitorDeviceRequest(String deviceToken, UUID userId) {
		return new VisitorDeviceRequest(
			deviceToken,
			DEFAULT_FINGERPRINT_HASH,
			userId,
			DEFAULT_USER_AGENT,
			DEFAULT_LANGUAGE,
			DEFAULT_TIMEZONE,
			DEFAULT_SCREEN_RESOLUTION,
			DEFAULT_LAST_IP,
			DEFAULT_LAST_LOCATION
		);
	}

	public static VisitorDeviceResponse visitorDeviceResponse() {
		return visitorDeviceResponse(DEFAULT_UUID, DEFAULT_DEVICE_TOKEN, null);
	}

	public static VisitorDeviceResponse visitorDeviceResponse(UUID uuid, String deviceToken, UUID userId) {
		return new VisitorDeviceResponse(
			uuid,
			deviceToken,
			DEFAULT_FINGERPRINT_HASH,
			userId,
			DEFAULT_USER_AGENT,
			DEFAULT_LANGUAGE,
			DEFAULT_TIMEZONE,
			DEFAULT_SCREEN_RESOLUTION,
			DEFAULT_LAST_IP,
			DEFAULT_LAST_LOCATION,
			DEFAULT_FIRST_SEEN_AT,
			DEFAULT_LAST_SEEN_AT
		);
	}
}
