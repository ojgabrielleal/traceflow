package com.traceflow.traceflow.factory;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import com.traceflow.traceflow.dto.monitoringevent.MonitoringEventRequest;
import com.traceflow.traceflow.dto.monitoringevent.MonitoringEventResponse;
import com.traceflow.traceflow.dto.visitordevice.VisitorDeviceRequest;

/**
 * Factory utilitária para criação determinística de DTOs de teste do domínio {@code MonitoringEvent}.
 */
public final class MonitoringEventFactory {

	public static final UUID DEFAULT_UUID = UUID.fromString("7f8b1c2d-3e4f-4a5b-9c6d-1e2f3a4b5c6d");
	public static final UUID DEFAULT_VISITOR_DEVICE_ID = VisitorDeviceFactory.DEFAULT_UUID;
	public static final String DEFAULT_SESSION_ID = "sess-123456";
	public static final String DEFAULT_EVENT_TYPE = "page_view";
	public static final String DEFAULT_PAGE_URL = "https://app.traceflow.com/dashboard";
	public static final String DEFAULT_REFERRER = "https://google.com";
	public static final String DEFAULT_IP_ADDRESS = "192.168.0.10";
	public static final Map<String, Object> DEFAULT_LOCATION = Map.of("country", "BR", "city", "São Paulo");
	public static final Map<String, Object> DEFAULT_REQUEST_DATA = Map.of("method", "GET", "status", 200);
	public static final Instant DEFAULT_OCCURRED_AT = Instant.parse("2026-11-30T12:00:00Z");
	public static final Instant DEFAULT_CREATED_AT = Instant.parse("2026-11-30T12:00:01Z");

	private MonitoringEventFactory() {}

	public static MonitoringEventRequest monitoringEventRequest() {
		return new MonitoringEventRequest(
			DEFAULT_VISITOR_DEVICE_ID,
			null,
			DEFAULT_SESSION_ID,
			DEFAULT_EVENT_TYPE,
			DEFAULT_PAGE_URL,
			DEFAULT_REFERRER,
			DEFAULT_IP_ADDRESS,
			DEFAULT_LOCATION,
			DEFAULT_REQUEST_DATA,
			DEFAULT_OCCURRED_AT
		);
	}

	public static MonitoringEventRequest monitoringEventRequest(VisitorDeviceRequest visitorDevice) {
		return new MonitoringEventRequest(
			null,
			visitorDevice,
			DEFAULT_SESSION_ID,
			DEFAULT_EVENT_TYPE,
			DEFAULT_PAGE_URL,
			DEFAULT_REFERRER,
			DEFAULT_IP_ADDRESS,
			DEFAULT_LOCATION,
			DEFAULT_REQUEST_DATA,
			DEFAULT_OCCURRED_AT
		);
	}

	public static MonitoringEventResponse monitoringEventResponse() {
		return monitoringEventResponse(DEFAULT_UUID, DEFAULT_VISITOR_DEVICE_ID, DEFAULT_EVENT_TYPE);
	}

	public static MonitoringEventResponse monitoringEventResponse(UUID uuid, UUID visitorDeviceId, String eventType) {
		return new MonitoringEventResponse(
			uuid,
			visitorDeviceId,
			DEFAULT_SESSION_ID,
			eventType,
			DEFAULT_PAGE_URL,
			DEFAULT_REFERRER,
			DEFAULT_IP_ADDRESS,
			DEFAULT_LOCATION,
			DEFAULT_REQUEST_DATA,
			DEFAULT_OCCURRED_AT,
			DEFAULT_CREATED_AT
		);
	}
}
