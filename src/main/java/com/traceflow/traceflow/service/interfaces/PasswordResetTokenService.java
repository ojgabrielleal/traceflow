package com.traceflow.traceflow.service.interfaces;

import java.time.Duration;
import java.util.Optional;

/**
 * Contrato para geração e consumo de tokens temporários de uso único para recuperação de senha.
 */
public interface PasswordResetTokenService {

	/**
	 * Gera e persiste um token temporário associado ao e-mail informado.
	 */
	String createToken(String email, Duration ttl);

	/**
	 * Valida e consome imediatamente o token, retornando o e-mail associado quando válido.
	 */
	Optional<String> consumeToken(String token);
}
