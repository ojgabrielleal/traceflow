package com.traceflow.traceflow.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.lang.reflect.Proxy;
import java.time.Duration;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.traceflow.traceflow.config.JwtProperties;
import com.traceflow.traceflow.dto.auth.AuthTokenResponse;
import com.traceflow.traceflow.dto.auth.LoginRequest;
import com.traceflow.traceflow.dto.auth.LogoutRequest;
import com.traceflow.traceflow.dto.auth.RenewTokenRequest;
import com.traceflow.traceflow.entity.User;
import com.traceflow.traceflow.entity.UserStatus;
import com.traceflow.traceflow.exception.InvalidAuthDataException;
import com.traceflow.traceflow.exception.InvalidCredentialsException;
import com.traceflow.traceflow.factory.AuthFactory;
import com.traceflow.traceflow.repository.UserRepository;
import com.traceflow.traceflow.service.interfaces.RefreshTokenRevocationService;

class AuthServiceTest {

	private Map<String, User> usersByEmail;
	private Set<String> revokedTokens;
	private PasswordEncoder passwordEncoder;
	private JwtService jwtService;
	private AuthService authService;

	@BeforeEach
	void setUp() {
		usersByEmail = new HashMap<>();
		revokedTokens = new HashSet<>();
		passwordEncoder = new BCryptPasswordEncoder();

		JwtProperties properties = new JwtProperties();
		properties.setIssuer("traceflow-test");
		properties.getAccess().setSecret("test-access-secret-key-with-at-least-32-chars");
		properties.getAccess().setExpirationMs(300_000L);
		properties.getRefresh().setSecret("test-refresh-secret-key-with-at-least-32-chars");
		properties.getRefresh().setExpirationMs(604_800_000L);

		jwtService = new JwtService(properties);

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

		RefreshTokenRevocationService revocationService = new RefreshTokenRevocationService() {
			@Override
			public void revoke(String refreshToken, Duration ttl) {
				revokedTokens.add(refreshToken);
			}

			@Override
			public boolean isRevoked(String refreshToken) {
				return revokedTokens.contains(refreshToken);
			}
		};

		authService = new AuthService(userRepository, passwordEncoder, jwtService, revocationService);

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

		User inactiveUser = User.builder()
			.id(2L)
			.uuid(UUID.randomUUID())
			.email("inativo@traceflow.com")
			.password(passwordEncoder.encode("SenhaForte@123"))
			.firstName("Joao")
			.lastName("Inativo")
			.status(UserStatus.INACTIVE)
			.build();
		usersByEmail.put(inactiveUser.getEmail(), inactiveUser);
	}

	@Test
	void login_shouldReturnTokensWhenCredentialsAreValid() {
		LoginRequest request = AuthFactory.loginRequest("maria@traceflow.com", "SenhaForte@123");

		AuthTokenResponse response = authService.login(request);

		assertThat(response.tokenType()).isEqualTo("Bearer");
		assertThat(jwtService.validateAccessToken(response.accessToken())).isTrue();
		assertThat(jwtService.validateRefreshToken(response.refreshToken())).isTrue();
	}

	@Test
	void login_shouldThrowInvalidCredentialsWhenPasswordIsWrong() {
		LoginRequest request = AuthFactory.loginRequest("maria@traceflow.com", "SenhaErrada");

		assertThatThrownBy(() -> authService.login(request))
			.isInstanceOf(InvalidCredentialsException.class);
	}

	@Test
	void login_shouldThrowInvalidCredentialsWhenUserDoesNotExistOrIsInactive() {
		assertThatThrownBy(() -> authService.login(AuthFactory.loginRequest("naoexiste@traceflow.com", "SenhaForte@123")))
			.isInstanceOf(InvalidCredentialsException.class);
		assertThatThrownBy(() -> authService.login(AuthFactory.loginRequest("inativo@traceflow.com", "SenhaForte@123")))
			.isInstanceOf(InvalidCredentialsException.class);
	}

	@Test
	void login_shouldThrowInvalidAuthDataWhenPayloadIsIncomplete() {
		assertThatThrownBy(() -> authService.login(AuthFactory.loginRequest("", "SenhaForte@123")))
			.isInstanceOf(InvalidAuthDataException.class);
		assertThatThrownBy(() -> authService.login(AuthFactory.loginRequest("maria@traceflow.com", "  ")))
			.isInstanceOf(InvalidAuthDataException.class);
	}

	@Test
	void renew_shouldReturnNewAccessTokenWhenRefreshTokenIsValid() {
		AuthTokenResponse loginResponse = authService.login(AuthFactory.loginRequest("maria@traceflow.com", "SenhaForte@123"));

		AuthTokenResponse renewResponse = authService.renew(new RenewTokenRequest(loginResponse.refreshToken()));

		assertThat(renewResponse.tokenType()).isEqualTo("Bearer");
		assertThat(jwtService.validateAccessToken(renewResponse.accessToken())).isTrue();
		assertThat(renewResponse.refreshToken()).isEqualTo(loginResponse.refreshToken());
	}

	@Test
	void renew_shouldThrowInvalidCredentialsWhenRefreshTokenIsInvalidOrAccessToken() {
		AuthTokenResponse loginResponse = authService.login(AuthFactory.loginRequest("maria@traceflow.com", "SenhaForte@123"));

		assertThatThrownBy(() -> authService.renew(new RenewTokenRequest("invalid.token")))
			.isInstanceOf(InvalidCredentialsException.class)
			.hasMessageContaining("Faça login novamente");
		assertThatThrownBy(() -> authService.renew(new RenewTokenRequest(loginResponse.accessToken())))
			.isInstanceOf(InvalidCredentialsException.class);
	}

	@Test
	void logout_shouldRevokeRefreshTokenAndBlockSubsequentRenew() {
		AuthTokenResponse loginResponse = authService.login(AuthFactory.loginRequest("maria@traceflow.com", "SenhaForte@123"));

		authService.logout(new LogoutRequest(loginResponse.refreshToken()));

		assertThat(revokedTokens).contains(loginResponse.refreshToken());
		assertThatThrownBy(() -> authService.renew(new RenewTokenRequest(loginResponse.refreshToken())))
			.isInstanceOf(InvalidCredentialsException.class)
			.hasMessageContaining("Faça login novamente");
	}

	@Test
	void logout_shouldThrowInvalidCredentialsWhenRefreshTokenIsInvalid() {
		assertThatThrownBy(() -> authService.logout(new LogoutRequest("invalid.token")))
			.isInstanceOf(InvalidCredentialsException.class);
	}
}
