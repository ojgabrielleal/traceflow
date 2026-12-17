package com.traceflow.traceflow.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import com.traceflow.traceflow.service.JwtService;

@WebMvcTest(controllers = SecurityConfigTest.TestEndpointsController.class)
@Import({
	SecurityConfig.class,
	JwtAuthenticationFilter.class,
	JwtService.class,
	JwtProperties.class,
	SecurityConfigTest.TestEndpointsController.class
})
class SecurityConfigTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private JwtService jwtService;

	@RestController
	static class TestEndpointsController {

		@GetMapping("/actuator/health")
		String health() {
			return "ok";
		}

		@GetMapping("/v3/api-docs/test")
		String apiDocs() {
			return "docs";
		}

		@GetMapping("/api/protected")
		String protectedEndpoint() {
			return "secret";
		}

		@PostMapping("/api/monitoring-events")
		String createMonitoringEvent() {
			return "created";
		}

		@GetMapping("/api/monitoring-events")
		String listMonitoringEvents() {
			return "events";
		}
	}

	@Test
	void shouldExposeBCryptPasswordEncoderBean() {
		String rawPassword = "plain-password";

		String encodedPassword = passwordEncoder.encode(rawPassword);

		assertThat(passwordEncoder).isInstanceOf(BCryptPasswordEncoder.class);
		assertThat(encodedPassword).isNotEqualTo(rawPassword);
		assertThat(passwordEncoder.matches(rawPassword, encodedPassword)).isTrue();
	}

	@Test
	void shouldAllowPublicAccessToActuatorHealthAndOpenApiEndpoints() throws Exception {
		mockMvc.perform(get("/actuator/health"))
			.andExpect(status().isOk());

		mockMvc.perform(get("/v3/api-docs/test"))
			.andExpect(status().isOk());
	}

	@Test
	void shouldDenyUnauthenticatedAccessToProtectedEndpoint() throws Exception {
		mockMvc.perform(get("/api/protected"))
			.andExpect(status().isForbidden());
	}

	@Test
	@WithMockUser
	void shouldAllowAuthenticatedAccessToProtectedEndpoint() throws Exception {
		mockMvc.perform(get("/api/protected"))
			.andExpect(status().isOk());
	}

	@Test
	void shouldAllowAccessToProtectedEndpointWithValidBearerAccessToken() throws Exception {
		String accessToken = jwtService.generateAccessToken("user@traceflow.com");

		mockMvc.perform(
			get("/api/protected")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
		)
			.andExpect(status().isOk());
	}

	@Test
	void shouldDenyAccessToProtectedEndpointWithInvalidBearerToken() throws Exception {
		mockMvc.perform(
			get("/api/protected")
				.header(HttpHeaders.AUTHORIZATION, "Bearer invalid.token.value")
		)
			.andExpect(status().isForbidden());
	}

	@Test
	void shouldAllowPublicPostAccessToMonitoringEventsEndpoint() throws Exception {
		mockMvc.perform(post("/api/monitoring-events"))
			.andExpect(status().isOk());
	}

	@Test
	void shouldDenyUnauthenticatedGetAccessToMonitoringEventsEndpoint() throws Exception {
		mockMvc.perform(get("/api/monitoring-events"))
			.andExpect(status().isForbidden());
	}
}
