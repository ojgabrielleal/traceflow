package com.traceflow.traceflow.service;

import java.time.Duration;
import java.time.Instant;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.traceflow.traceflow.dto.auth.AuthTokenResponse;
import com.traceflow.traceflow.dto.auth.LoginRequest;
import com.traceflow.traceflow.dto.auth.LogoutRequest;
import com.traceflow.traceflow.dto.auth.RenewTokenRequest;
import com.traceflow.traceflow.entity.User;
import com.traceflow.traceflow.entity.UserStatus;
import com.traceflow.traceflow.exception.InvalidAuthDataException;
import com.traceflow.traceflow.exception.InvalidCredentialsException;
import com.traceflow.traceflow.repository.UserRepository;
import com.traceflow.traceflow.service.interfaces.RefreshTokenRevocationService;

import lombok.RequiredArgsConstructor;

/**
 * Serviço responsável pelo fluxo de autenticação (login, renew e logout).
 */
@Service
@RequiredArgsConstructor
public class AuthService {

	private static final String TOKEN_TYPE = "Bearer";
	private static final String INVALID_CREDENTIALS_MESSAGE = "Credenciais inválidas";
	private static final String INVALID_REFRESH_TOKEN_MESSAGE = "Refresh token inválido ou expirado. Faça login novamente.";

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;
	private final RefreshTokenRevocationService refreshTokenRevocationService;

	/**
	 * Autentica o usuário por e-mail e senha e emite access token e refresh token.
	 */
	public AuthTokenResponse login(LoginRequest request) {
		if (request == null || isBlank(request.email()) || isBlank(request.password())) {
			throw new InvalidAuthDataException("E-mail e senha são obrigatórios");
		}

		User user = userRepository.findByEmail(request.email().trim())
			.filter(found -> found.getStatus() == UserStatus.ACTIVE)
			.orElseThrow(() -> new InvalidCredentialsException(INVALID_CREDENTIALS_MESSAGE));

		if (!passwordEncoder.matches(request.password(), user.getPassword())) {
			throw new InvalidCredentialsException(INVALID_CREDENTIALS_MESSAGE);
		}

		String accessToken = jwtService.generateAccessToken(user.getEmail());
		String refreshToken = jwtService.generateRefreshToken(user.getEmail());

		return new AuthTokenResponse(accessToken, refreshToken, TOKEN_TYPE);
	}

	/**
	 * Valida o refresh token e gera um novo access token.
	 */
	public AuthTokenResponse renew(RenewTokenRequest request) {
		if (request == null || isBlank(request.refreshToken())) {
			throw new InvalidAuthDataException("Refresh token é obrigatório");
		}

		String refreshToken = request.refreshToken().trim();

		if (!jwtService.validateRefreshToken(refreshToken) || refreshTokenRevocationService.isRevoked(refreshToken)) {
			throw new InvalidCredentialsException(INVALID_REFRESH_TOKEN_MESSAGE);
		}

		String email = jwtService.extractSubjectFromRefreshToken(refreshToken);

		User user = userRepository.findByEmail(email)
			.filter(found -> found.getStatus() == UserStatus.ACTIVE)
			.orElseThrow(() -> new InvalidCredentialsException(INVALID_REFRESH_TOKEN_MESSAGE));

		String newAccessToken = jwtService.generateAccessToken(user.getEmail());

		return new AuthTokenResponse(newAccessToken, refreshToken, TOKEN_TYPE);
	}

	/**
	 * Revoga o refresh token informado para efetuar o logout do usuário.
	 */
	public void logout(LogoutRequest request) {
		if (request == null || isBlank(request.refreshToken())) {
			throw new InvalidAuthDataException("Refresh token é obrigatório");
		}

		String refreshToken = request.refreshToken().trim();

		if (!jwtService.validateRefreshToken(refreshToken)) {
			throw new InvalidCredentialsException(INVALID_REFRESH_TOKEN_MESSAGE);
		}

		Instant expiresAt = jwtService.extractExpirationFromRefreshToken(refreshToken);
		Duration remainingTtl = Duration.between(Instant.now(), expiresAt);

		if (!remainingTtl.isNegative() && !remainingTtl.isZero()) {
			refreshTokenRevocationService.revoke(refreshToken, remainingTtl);
		}
	}

	private boolean isBlank(String value) {
		return value == null || value.isBlank();
	}
}
