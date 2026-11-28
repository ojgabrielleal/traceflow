package com.traceflow.traceflow.exception;

import java.util.UUID;

/**
 * Exceção lançada quando um usuário não é encontrado pelo seu identificador público.
 */
public class UserNotFoundException extends RuntimeException {

	public UserNotFoundException(UUID uuid) {
		super("Usuário não encontrado para o UUID: " + uuid);
	}
}
