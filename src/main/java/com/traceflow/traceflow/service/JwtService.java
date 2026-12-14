package com.traceflow.traceflow.service;

import java.time.Instant;

import org.springframework.stereotype.Service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.traceflow.traceflow.config.JwtProperties;

import lombok.RequiredArgsConstructor;

/**
 * Serviço responsável pela geração e validação de tokens JWT (access e refresh).
 */
@Service
@RequiredArgsConstructor
public class JwtService {

	private static final String TOKEN_TYPE_CLAIM = "type";
	private static final String ACCESS_TOKEN_TYPE = "access";
	private static final String REFRESH_TOKEN_TYPE = "refresh";

	private final JwtProperties jwtProperties;

	public String generateAccessToken(String subject) {
		return generateToken(
			subject,
			ACCESS_TOKEN_TYPE,
			Algorithm.HMAC256(jwtProperties.getAccess().getSecret()),
			jwtProperties.getAccess().getExpirationMs()
		);
	}

	public String generateRefreshToken(String subject) {
		return generateToken(
			subject,
			REFRESH_TOKEN_TYPE,
			Algorithm.HMAC256(jwtProperties.getRefresh().getSecret()),
			jwtProperties.getRefresh().getExpirationMs()
		);
	}

	public boolean validateAccessToken(String token) {
		return validateToken(
			token,
			ACCESS_TOKEN_TYPE,
			Algorithm.HMAC256(jwtProperties.getAccess().getSecret())
		);
	}

	public boolean validateRefreshToken(String token) {
		return validateToken(
			token,
			REFRESH_TOKEN_TYPE,
			Algorithm.HMAC256(jwtProperties.getRefresh().getSecret())
		);
	}

	private String generateToken(String subject, String tokenType, Algorithm algorithm, long expirationMs) {
		if (subject == null || subject.isBlank()) {
			throw new IllegalArgumentException("Subject não pode ser nulo ou vazio.");
		}

		Instant now = Instant.now();

		return JWT.create()
			.withIssuer(jwtProperties.getIssuer())
			.withSubject(subject)
			.withClaim(TOKEN_TYPE_CLAIM, tokenType)
			.withIssuedAt(now)
			.withExpiresAt(now.plusMillis(expirationMs))
			.sign(algorithm);
	}

	private boolean validateToken(String token, String expectedType, Algorithm algorithm) {
		if (token == null || token.isBlank()) {
			return false;
		}

		try {
			JWT.require(algorithm)
				.withIssuer(jwtProperties.getIssuer())
				.withClaim(TOKEN_TYPE_CLAIM, expectedType)
				.build()
				.verify(token);

			return true;
		} catch (JWTVerificationException exception) {
			return false;
		}
	}
}
