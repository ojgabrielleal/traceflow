package com.traceflow.traceflow.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.traceflow.traceflow.dto.ErrorResponse;
import com.traceflow.traceflow.dto.auth.AuthTokenResponse;
import com.traceflow.traceflow.dto.auth.ForgotPasswordRequest;
import com.traceflow.traceflow.dto.auth.LoginRequest;
import com.traceflow.traceflow.dto.auth.LogoutRequest;
import com.traceflow.traceflow.dto.auth.RenewTokenRequest;
import com.traceflow.traceflow.dto.auth.ResetPasswordRequest;
import com.traceflow.traceflow.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

/**
 * Endpoints REST de autenticação (login, renew e logout).
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticação", description = "Operações de login, renovação de token e logout via JWT")
public class AuthController {

	private final AuthService authService;

	/**
	 * Autentica o usuário e retorna access token e refresh token.
	 */
	@Operation(summary = "Autenticar usuário", description = "Valida e-mail e senha e retorna access token e refresh token JWT.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Autenticação realizada com sucesso",
			content = @Content(schema = @Schema(implementation = AuthTokenResponse.class))),
		@ApiResponse(responseCode = "400", description = "Payload inválido",
			content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "401", description = "Credenciais inválidas",
			content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
	})
	@PostMapping("/login")
	public ResponseEntity<AuthTokenResponse> login(@RequestBody LoginRequest request) {
		return ResponseEntity.ok(authService.login(request));
	}

	/**
	 * Renova o access token a partir de um refresh token válido.
	 */
	@Operation(summary = "Renovar access token", description = "Valida o refresh token e gera um novo access token JWT.")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Access token renovado com sucesso",
			content = @Content(schema = @Schema(implementation = AuthTokenResponse.class))),
		@ApiResponse(responseCode = "400", description = "Payload inválido",
			content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "401", description = "Refresh token inválido, expirado ou revogado",
			content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
	})
	@PostMapping("/renew")
	public ResponseEntity<AuthTokenResponse> renew(@RequestBody RenewTokenRequest request) {
		return ResponseEntity.ok(authService.renew(request));
	}

	/**
	 * Efetua o logout revogando o refresh token informado.
	 */
	@Operation(summary = "Deslogar usuário", description = "Revoga o refresh token informado, impedindo novas renovações.")
	@ApiResponses({
		@ApiResponse(responseCode = "204", description = "Logout realizado com sucesso"),
		@ApiResponse(responseCode = "400", description = "Payload inválido",
			content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
		@ApiResponse(responseCode = "401", description = "Refresh token inválido ou expirado",
			content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
	})
	@PostMapping("/logout")
	public ResponseEntity<Void> logout(@RequestBody LogoutRequest request) {
		authService.logout(request);

		return ResponseEntity.noContent().build();
	}

	/**
	 * Solicita a recuperação de senha por e-mail sem expor se o usuário existe.
	 */
	@Operation(
		summary = "Solicitar recuperação de senha",
		description = "Gera um token temporário de uso único para redefinição de senha caso o e-mail esteja ativo."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "202", description = "Solicitação aceita para processamento"),
		@ApiResponse(responseCode = "400", description = "Payload inválido",
			content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
	})
	@PostMapping("/forgot-password")
	public ResponseEntity<Void> forgotPassword(@RequestBody ForgotPasswordRequest request) {
		authService.forgotPassword(request);

		return ResponseEntity.accepted().build();
	}

	/**
	 * Redefine a senha do usuário a partir de um token temporário válido.
	 */
	@Operation(
		summary = "Redefinir senha",
		description = "Valida e consome o token temporário de recuperação e atualiza a senha do usuário."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "204", description = "Senha redefinida com sucesso"),
		@ApiResponse(responseCode = "400", description = "Token inválido, expirado ou nova senha inválida",
			content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
	})
	@PostMapping("/reset-password")
	public ResponseEntity<Void> resetPassword(@RequestBody ResetPasswordRequest request) {
		authService.resetPassword(request);

		return ResponseEntity.noContent().build();
	}
}
