package com.traceflow.traceflow.exception;

/**
 * Exceção lançada quando credenciais ou tokens de autenticação são inválidos.
 */
public class InvalidCredentialsException extends RuntimeException {

	public InvalidCredentialsException(String message) {
		super(message);
	}
}
