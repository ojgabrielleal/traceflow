package com.traceflow.traceflow.service.interfaces;

import java.time.Duration;

/**
 * Contrato para envio de notificações de recuperação de senha ao usuário.
 */
public interface PasswordResetNotificationService {

	/**
	 * Envia o token de recuperação de senha para o e-mail informado.
	 */
	void sendPasswordResetToken(String email, String token, Duration ttl);
}
