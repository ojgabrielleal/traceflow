package com.traceflow.traceflow.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.traceflow.traceflow.dto.PageResponse;
import com.traceflow.traceflow.dto.monitoringevent.MonitoringEventRequest;
import com.traceflow.traceflow.dto.monitoringevent.MonitoringEventResponse;
import com.traceflow.traceflow.exception.InvalidMonitoringEventDataException;
import com.traceflow.traceflow.exception.InvalidVisitorDeviceDataException;
import com.traceflow.traceflow.service.MonitoringEventService;

@WebMvcTest(MonitoringEventController.class)
class MonitoringEventControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private MonitoringEventService monitoringEventService;

	@Test
	void indexShouldDelegateToServiceAndReturnMonitoringEvents() throws Exception {
		UUID eventUuid = UUID.randomUUID();
		UUID visitorDeviceId = UUID.randomUUID();
		Instant now = Instant.parse("2026-12-12T20:00:00Z");
		MonitoringEventResponse response = new MonitoringEventResponse(
			eventUuid,
			visitorDeviceId,
			"sess-123",
			"page_view",
			"https://app.traceflow.com/dashboard",
			"https://google.com",
			"192.168.0.10",
			Map.of("country", "BR"),
			Map.of("method", "GET"),
			now,
			now
		);

		PageResponse<MonitoringEventResponse> pageResponse = new PageResponse<>(
			List.of(response),
			0,
			20,
			1,
			1,
			true,
			true
		);

		when(monitoringEventService.index(null, null, null, null, null, null, null, null))
			.thenReturn(pageResponse);

		mockMvc.perform(get("/api/monitoring-events"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.content.length()").value(1))
			.andExpect(jsonPath("$.content[0].uuid").value(eventUuid.toString()))
			.andExpect(jsonPath("$.content[0].visitorDeviceId").value(visitorDeviceId.toString()))
			.andExpect(jsonPath("$.content[0].eventType").value("page_view"))
			.andExpect(jsonPath("$.totalElements").value(1));

		verify(monitoringEventService).index(null, null, null, null, null, null, null, null);
	}

	@Test
	void storeShouldDelegateToServiceAndReturnCreatedMonitoringEvent() throws Exception {
		UUID eventUuid = UUID.randomUUID();
		UUID visitorDeviceId = UUID.randomUUID();
		Instant now = Instant.parse("2026-12-12T20:00:00Z");
		MonitoringEventResponse response = new MonitoringEventResponse(
			eventUuid,
			visitorDeviceId,
			"sess-123",
			"page_view",
			"https://app.traceflow.com/dashboard",
			null,
			"192.168.0.10",
			null,
			null,
			now,
			now
		);

		when(monitoringEventService.store(any(MonitoringEventRequest.class), eq("203.0.113.10"), eq("TraceFlowTestAgent/1.0")))
			.thenReturn(response);

		mockMvc.perform(
			post("/api/monitoring-events")
				.header("X-Forwarded-For", "203.0.113.10, 10.0.0.1")
				.header(HttpHeaders.USER_AGENT, "TraceFlowTestAgent/1.0")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
					{
						"visitorDevice": {
							"deviceToken": "device-token-123",
							"userAgent": "Mozilla/5.0"
						},
						"sessionId": "sess-123",
						"eventType": "page_view",
						"pageUrl": "https://app.traceflow.com/dashboard",
						"ipAddress": "192.168.0.10"
					}
					""")
		)
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.uuid").value(eventUuid.toString()))
			.andExpect(jsonPath("$.visitorDeviceId").value(visitorDeviceId.toString()))
			.andExpect(jsonPath("$.eventType").value("page_view"));

		verify(monitoringEventService).store(any(MonitoringEventRequest.class), eq("203.0.113.10"), eq("TraceFlowTestAgent/1.0"));
	}

	@Test
	void storeShouldReturnBadRequestWhenEventDataIsInvalid() throws Exception {
		when(monitoringEventService.store(any(MonitoringEventRequest.class), nullable(String.class), nullable(String.class)))
			.thenThrow(new InvalidMonitoringEventDataException("eventType é obrigatório"));

		mockMvc.perform(
			post("/api/monitoring-events")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
					{
						"eventType": ""
					}
					""")
		)
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.status").value(400))
			.andExpect(jsonPath("$.message").value("eventType é obrigatório"));
	}

	@Test
	void storeShouldReturnBadRequestWhenVisitorDeviceDataIsInvalid() throws Exception {
		when(monitoringEventService.store(any(MonitoringEventRequest.class), nullable(String.class), nullable(String.class)))
			.thenThrow(new InvalidVisitorDeviceDataException("deviceToken é obrigatório"));

		mockMvc.perform(
			post("/api/monitoring-events")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
					{
						"visitorDevice": {
							"deviceToken": ""
						},
						"eventType": "page_view"
					}
					""")
		)
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.status").value(400))
			.andExpect(jsonPath("$.message").value("deviceToken é obrigatório"));
	}
}
