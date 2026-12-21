package com.traceflow.traceflow.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import com.traceflow.traceflow.service.ApiKeyService;
import com.traceflow.traceflow.service.interfaces.MonitoringRateLimiterService;

class MonitoringIngestionFilterTest {

	@Test
	void shouldRejectPostWithoutApiKeyWithUnauthorized() throws Exception {
		MonitoringIngestionFilter filter = createFilter(clientKey -> true, List.of("valid-key"));
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/monitoring-events");
		request.setServletPath("/api/monitoring-events");
		MockHttpServletResponse response = new MockHttpServletResponse();
		MockFilterChain chain = new MockFilterChain();

		filter.doFilter(request, response, chain);

		assertEquals(401, response.getStatus());
		assertTrue(response.getContentAsString().contains("API Key ausente ou inválida"));
		assertEquals(null, chain.getRequest());
	}

	@Test
	void shouldRejectPostWithInvalidApiKeyWithUnauthorized() throws Exception {
		MonitoringIngestionFilter filter = createFilter(clientKey -> true, List.of("valid-key"));
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/monitoring-events");
		request.setServletPath("/api/monitoring-events");
		request.addHeader(MonitoringIngestionFilter.API_KEY_HEADER, "wrong-key");
		MockHttpServletResponse response = new MockHttpServletResponse();
		MockFilterChain chain = new MockFilterChain();

		filter.doFilter(request, response, chain);

		assertEquals(401, response.getStatus());
		assertTrue(response.getContentAsString().contains("API Key ausente ou inválida"));
		assertEquals(null, chain.getRequest());
	}

	@Test
	void shouldAllowPostWithValidApiKeyWhenWithinRateLimit() throws Exception {
		MonitoringIngestionFilter filter = createFilter(clientKey -> true, List.of("valid-key"));
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/monitoring-events");
		request.setServletPath("/api/monitoring-events");
		request.addHeader(MonitoringIngestionFilter.API_KEY_HEADER, "valid-key");
		MockHttpServletResponse response = new MockHttpServletResponse();
		MockFilterChain chain = new MockFilterChain();

		filter.doFilter(request, response, chain);

		assertEquals(200, response.getStatus());
		assertEquals(request, chain.getRequest());
	}

	@Test
	void shouldReturnTooManyRequestsWhenRateLimitIsExceeded() throws Exception {
		MonitoringIngestionFilter filter = createFilter(clientKey -> false, List.of("valid-key"));
		MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/monitoring-events");
		request.setServletPath("/api/monitoring-events");
		request.addHeader(MonitoringIngestionFilter.API_KEY_HEADER, "valid-key");
		request.setRemoteAddr("203.0.113.20");
		MockHttpServletResponse response = new MockHttpServletResponse();
		MockFilterChain chain = new MockFilterChain();

		filter.doFilter(request, response, chain);

		assertEquals(429, response.getStatus());
		assertTrue(response.getContentAsString().contains("Limite de requisições excedido"));
		assertEquals(null, chain.getRequest());
	}

	@Test
	void shouldNotFilterGetRequestsToMonitoringEvents() {
		MonitoringIngestionFilter filter = createFilter(clientKey -> true, List.of("valid-key"));
		MockHttpServletRequest getRequest = new MockHttpServletRequest("GET", "/api/monitoring-events");
		getRequest.setServletPath("/api/monitoring-events");
		MockHttpServletRequest postRequest = new MockHttpServletRequest("POST", "/api/monitoring-events");
		postRequest.setServletPath("/api/monitoring-events");

		assertTrue(filter.shouldNotFilter(getRequest));
		assertFalse(filter.shouldNotFilter(postRequest));
	}

	private MonitoringIngestionFilter createFilter(
		MonitoringRateLimiterService rateLimiter,
		List<String> apiKeys
	) {
		StaticListableBeanFactory beanFactory = new StaticListableBeanFactory();
		beanFactory.addBean("monitoringRateLimiterService", rateLimiter);
		ObjectProvider<MonitoringRateLimiterService> provider = beanFactory.getBeanProvider(MonitoringRateLimiterService.class);
		ObjectProvider<ApiKeyService> apiKeyProvider = beanFactory.getBeanProvider(ApiKeyService.class);

		return new MonitoringIngestionFilter(provider, apiKeyProvider, apiKeys);
	}
}
