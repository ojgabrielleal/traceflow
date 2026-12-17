package com.traceflow.traceflow.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

class ClientIpExtractorTest {

	@Test
	void shouldReturnNullWhenRequestIsNull() {
		assertNull(ClientIpExtractor.extract(null));
	}

	@Test
	void shouldExtractFirstValidIpFromXForwardedForHeader() {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.addHeader("X-Forwarded-For", "unknown, 203.0.113.195, 70.41.3.18");
		request.addHeader("X-Real-IP", "198.51.100.10");
		request.setRemoteAddr("127.0.0.1");

		String extractedIp = ClientIpExtractor.extract(request);

		assertEquals("203.0.113.195", extractedIp);
	}

	@Test
	void shouldFallbackToXRealIpWhenXForwardedForIsMissingOrBlank() {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.addHeader("X-Forwarded-For", "   ");
		request.addHeader("X-Real-IP", "198.51.100.42");
		request.setRemoteAddr("127.0.0.1");

		String extractedIp = ClientIpExtractor.extract(request);

		assertEquals("198.51.100.42", extractedIp);
	}

	@Test
	void shouldFallbackToRemoteAddrWhenProxyHeadersAreAbsent() {
		MockHttpServletRequest request = new MockHttpServletRequest();
		request.setRemoteAddr("10.0.0.15");

		String extractedIp = ClientIpExtractor.extract(request);

		assertEquals("10.0.0.15", extractedIp);
	}

	@Test
	void shouldTruncateIpLongerThan45Characters() {
		MockHttpServletRequest request = new MockHttpServletRequest();
		String oversizedIp = "2001:0db8:85a3:0000:0000:8a2e:0370:7334:extra:segment";
		request.addHeader("X-Real-IP", oversizedIp);

		String extractedIp = ClientIpExtractor.extract(request);

		assertEquals(45, extractedIp.length());
		assertEquals(oversizedIp.substring(0, 45), extractedIp);
	}
}
