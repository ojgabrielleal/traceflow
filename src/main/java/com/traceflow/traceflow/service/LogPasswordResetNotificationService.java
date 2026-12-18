package com.traceflow.traceflow.service;

import java.time.Duration;

import org.springframework.stereotype.Service;

import com.traceflow.traceflow.service.interfaces.PasswordResetNotificationService;

import lombok.extern.slf4j.Slf4j;

/**
 * Implementação inicial de notificação de recuperação de senha via log,
 * desacoplada de provedores SMTP/externos.
 */
@Slf4j
@Service
public class LogPasswordResetNotificationService implements PasswordResetNotificationService {

	@Override
	public void sendPasswordResetToken(String email, String token, Duration ttl) {
		log.info(
			"Solicitação de recuperação de senha gerada para {} (validade: {} minutos)",
			email,
			ttl.toMinutes()
		);
	}
}
