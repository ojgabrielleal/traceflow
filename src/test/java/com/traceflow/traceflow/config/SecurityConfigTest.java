package com.traceflow.traceflow.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@WebMvcTest(controllers = SecurityConfigTest.TestEndpointsController.class)
@Import({ SecurityConfig.class, SecurityConfigTest.TestEndpointsController.class })
class SecurityConfigTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private PasswordEncoder passwordEncoder;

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
}
