package com.traceflow.traceflow.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.lang.reflect.Proxy;
import java.time.Duration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.traceflow.traceflow.config.JwtAuthenticationFilter;
import com.traceflow.traceflow.config.JwtProperties;
import com.traceflow.traceflow.config.SecurityConfig;
import com.traceflow.traceflow.entity.User;
import com.traceflow.traceflow.entity.UserStatus;
import com.traceflow.traceflow.exception.GlobalExceptionHandler;
import com.traceflow.traceflow.repository.UserRepository;
import com.traceflow.traceflow.service.AuthService;
import com.traceflow.traceflow.service.JwtService;
import com.traceflow.traceflow.service.interfaces.RefreshTokenRevocationService;

@WebMvcTest(controllers = AuthController.class)
@Import({
	SecurityConfig.class,
	JwtAuthenticationFilter.class,
	JwtService.class,
	JwtProperties.class,
	GlobalExceptionHandler.class,
	AuthControllerTest.AuthTestConfig.class
})
class AuthControllerTest {

	@Autowired
	private MockMvc mockMvc;

	private final ObjectMapper objectMapper = new ObjectMapper();

	@TestConfiguration
	static class AuthTestConfig {

		@Bean
		AuthService authService(PasswordEncoder passwordEncoder, JwtService jwtService) {
			Map<String, User> usersByEmail = new HashMap<>();
			User activeUser = User.builder()
				.id(1L)
				.uuid(UUID.randomUUID())
				.email("maria@traceflow.com")
				.password(passwordEncoder.encode("SenhaForte@123"))
				.firstName("Maria")
				.lastName("Silva")
				.status(UserStatus.ACTIVE)
				.build();
			usersByEmail.put(activeUser.getEmail(), activeUser);

			UserRepository userRepository = (UserRepository) Proxy.newProxyInstance(
				UserRepository.class.getClassLoader(),
				new Class<?>[] { UserRepository.class },
				(proxy, method, args) -> {
					if ("findByEmail".equals(method.getName())) {
						return Optional.ofNullable(usersByEmail.get(args[0]));
					}

					throw new UnsupportedOperationException(method.getName());
				}
			);

			Set<String> revoked = new HashSet<>();
			RefreshTokenRevocationService revocationService = new RefreshTokenRevocationService() {
				@Override
				public void revoke(String refreshToken, Duration ttl) {
					revoked.add(refreshToken);
				}

				@Override
				public boolean isRevoked(String refreshToken) {
					return revoked.contains(refreshToken);
				}
			};

			return new AuthService(userRepository, passwordEncoder, jwtService, revocationService);
		}
	}

	@Test
	void login_shouldReturn200WithTokensWhenCredentialsAreValid() throws Exception {
		String body = """
			{"email":"maria@traceflow.com","password":"SenhaForte@123"}
			""";

		mockMvc.perform(
			post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body)
		)
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.accessToken").isNotEmpty())
			.andExpect(jsonPath("$.refreshToken").isNotEmpty())
			.andExpect(jsonPath("$.tokenType").value("Bearer"));
	}

	@Test
	void login_shouldReturn401WhenCredentialsAreInvalid() throws Exception {
		String body = """
			{"email":"maria@traceflow.com","password":"wrong"}
			""";

		mockMvc.perform(
			post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(body)
		)
			.andExpect(status().isUnauthorized());
	}

	@Test
	void renewAndLogout_shouldRenewBeforeLogoutAndRejectAfterLogout() throws Exception {
		String loginBody = """
			{"email":"maria@traceflow.com","password":"SenhaForte@123"}
			""";

		MvcResult loginResult = mockMvc.perform(
			post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content(loginBody)
		)
			.andExpect(status().isOk())
			.andReturn();

		JsonNode json = objectMapper.readTree(loginResult.getResponse().getContentAsString());
		String refreshToken = json.get("refreshToken").asText();
		String tokenBody = "{\"refreshToken\":\"" + refreshToken + "\"}";

		mockMvc.perform(
			post("/api/auth/renew")
				.contentType(MediaType.APPLICATION_JSON)
				.content(tokenBody)
		)
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.accessToken").isNotEmpty())
			.andExpect(jsonPath("$.tokenType").value("Bearer"));

		mockMvc.perform(
			post("/api/auth/logout")
				.contentType(MediaType.APPLICATION_JSON)
				.content(tokenBody)
		)
			.andExpect(status().isNoContent());

		mockMvc.perform(
			post("/api/auth/renew")
				.contentType(MediaType.APPLICATION_JSON)
				.content(tokenBody)
		)
			.andExpect(status().isUnauthorized());
	}
}
