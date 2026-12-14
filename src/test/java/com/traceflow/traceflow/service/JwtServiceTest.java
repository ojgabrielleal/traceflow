package com.traceflow.traceflow.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.traceflow.traceflow.config.JwtProperties;

class JwtServiceTest {

	private static final String ISSUER = "traceflow-test";
	private static final String ACCESS_SECRET = "test-access-secret-key-with-at-least-32-chars";
	private static final String REFRESH_SECRET = "test-refresh-secret-key-with-at-least-32-chars";
	private static final long ACCESS_EXPIRATION_MS = 60_000L;
	private static final long REFRESH_EXPIRATION_MS = 120_000L;

	private JwtService jwtService;

	@BeforeEach
	void setUp() {
		jwtService = new JwtService(
			createJwtProperties(ACCESS_SECRET, ACCESS_EXPIRATION_MS, REFRESH_SECRET, REFRESH_EXPIRATION_MS)
		);
	}

	@Test
	void generateAccessToken_shouldGenerateValidAccessToken() {
		String subject = "user@traceflow.com";

		String token = jwtService.generateAccessToken(subject);

		assertThat(token).isNotBlank();
		assertThat(jwtService.validateAccessToken(token)).isTrue();
	}

	@Test
	void generateRefreshToken_shouldGenerateValidRefreshToken() {
		String subject = "user@traceflow.com";

		String token = jwtService.generateRefreshToken(subject);

		assertThat(token).isNotBlank();
		assertThat(jwtService.validateRefreshToken(token)).isTrue();
	}

	@Test
	void validateAccessToken_shouldRejectRefreshToken() {
		String refreshToken = jwtService.generateRefreshToken("user@traceflow.com");

		boolean valid = jwtService.validateAccessToken(refreshToken);

		assertThat(valid).isFalse();
	}

	@Test
	void validateRefreshToken_shouldRejectAccessToken() {
		String accessToken = jwtService.generateAccessToken("user@traceflow.com");

		boolean valid = jwtService.validateRefreshToken(accessToken);

		assertThat(valid).isFalse();
	}

	@Test
	void validateAccessToken_shouldRejectExpiredToken() {
		JwtService expiredService = new JwtService(
			createJwtProperties(ACCESS_SECRET, -1_000L, REFRESH_SECRET, REFRESH_EXPIRATION_MS)
		);
		String expiredToken = expiredService.generateAccessToken("user@traceflow.com");

		boolean valid = jwtService.validateAccessToken(expiredToken);

		assertThat(valid).isFalse();
	}

	@Test
	void validateRefreshToken_shouldRejectExpiredToken() {
		JwtService expiredService = new JwtService(
			createJwtProperties(ACCESS_SECRET, ACCESS_EXPIRATION_MS, REFRESH_SECRET, -1_000L)
		);
		String expiredToken = expiredService.generateRefreshToken("user@traceflow.com");

		boolean valid = jwtService.validateRefreshToken(expiredToken);

		assertThat(valid).isFalse();
	}

	@Test
	void validateAccessToken_shouldRejectTokenSignedWithDifferentSecret() {
		JwtService otherSecretService = new JwtService(
			createJwtProperties(
				"another-access-secret-key-with-at-least-32-chars",
				ACCESS_EXPIRATION_MS,
				REFRESH_SECRET,
				REFRESH_EXPIRATION_MS
			)
		);
		String tokenFromOtherSecret = otherSecretService.generateAccessToken("user@traceflow.com");

		boolean valid = jwtService.validateAccessToken(tokenFromOtherSecret);

		assertThat(valid).isFalse();
	}

	@Test
	void validateRefreshToken_shouldRejectTokenSignedWithDifferentSecret() {
		JwtService otherSecretService = new JwtService(
			createJwtProperties(
				ACCESS_SECRET,
				ACCESS_EXPIRATION_MS,
				"another-refresh-secret-key-with-at-least-32-chars",
				REFRESH_EXPIRATION_MS
			)
		);
		String tokenFromOtherSecret = otherSecretService.generateRefreshToken("user@traceflow.com");

		boolean valid = jwtService.validateRefreshToken(tokenFromOtherSecret);

		assertThat(valid).isFalse();
	}

	@Test
	void validateTokens_shouldRejectNullBlankAndMalformedTokens() {
		String malformedToken = "not.a.valid.jwt";

		assertThat(jwtService.validateAccessToken(null)).isFalse();
		assertThat(jwtService.validateAccessToken("   ")).isFalse();
		assertThat(jwtService.validateAccessToken(malformedToken)).isFalse();
		assertThat(jwtService.validateRefreshToken(null)).isFalse();
		assertThat(jwtService.validateRefreshToken("   ")).isFalse();
		assertThat(jwtService.validateRefreshToken(malformedToken)).isFalse();
	}

	@Test
	void generateTokens_shouldRejectNullOrBlankSubject() {
		assertThatThrownBy(() -> jwtService.generateAccessToken(null))
			.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> jwtService.generateAccessToken("   "))
			.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> jwtService.generateRefreshToken(null))
			.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> jwtService.generateRefreshToken("   "))
			.isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void extractSubjectAndExpiration_shouldReturnExpectedClaims() {
		String subject = "user@traceflow.com";
		String accessToken = jwtService.generateAccessToken(subject);
		String refreshToken = jwtService.generateRefreshToken(subject);

		assertThat(jwtService.extractSubjectFromAccessToken(accessToken)).isEqualTo(subject);
		assertThat(jwtService.extractSubjectFromRefreshToken(refreshToken)).isEqualTo(subject);
		assertThat(jwtService.extractExpirationFromRefreshToken(refreshToken)).isNotNull();
	}

	private JwtProperties createJwtProperties(
		String accessSecret,
		long accessExpirationMs,
		String refreshSecret,
		long refreshExpirationMs
	) {
		JwtProperties properties = new JwtProperties();
		properties.setIssuer(ISSUER);
		properties.getAccess().setSecret(accessSecret);
		properties.getAccess().setExpirationMs(accessExpirationMs);
		properties.getRefresh().setSecret(refreshSecret);
		properties.getRefresh().setExpirationMs(refreshExpirationMs);

		return properties;
	}
}
