package com.traceflow.traceflow.factory;

import com.traceflow.traceflow.dto.auth.AuthTokenResponse;
import com.traceflow.traceflow.dto.auth.LoginRequest;

/**
 * Factory utilitária para criação determinística de DTOs de teste do domínio de autenticação.
 */
public final class AuthFactory {

	public static final String DEFAULT_EMAIL = UserFactory.DEFAULT_EMAIL;
	public static final String DEFAULT_PASSWORD = UserFactory.DEFAULT_PASSWORD;
	public static final String DEFAULT_ACCESS_TOKEN = "access-token-test";
	public static final String DEFAULT_REFRESH_TOKEN = "refresh-token-test";
	public static final String DEFAULT_TOKEN_TYPE = "Bearer";

	private AuthFactory() {}

	public static LoginRequest loginRequest() {
		return loginRequest(DEFAULT_EMAIL, DEFAULT_PASSWORD);
	}

	public static LoginRequest loginRequest(String email, String password) {
		return new LoginRequest(
			email,
			password
		);
	}

	public static AuthTokenResponse authTokenResponse() {
		return authTokenResponse(DEFAULT_ACCESS_TOKEN, DEFAULT_REFRESH_TOKEN);
	}

	public static AuthTokenResponse authTokenResponse(String accessToken, String refreshToken) {
		return new AuthTokenResponse(
			accessToken,
			refreshToken,
			DEFAULT_TOKEN_TYPE
		);
	}
}
