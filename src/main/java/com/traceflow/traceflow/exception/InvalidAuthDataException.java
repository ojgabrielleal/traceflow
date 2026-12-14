package com.traceflow.traceflow.exception;

/**
 * Exceção lançada quando dados obrigatórios de autenticação não são informados.
 */
public class InvalidAuthDataException extends RuntimeException {

	public InvalidAuthDataException(String message) {
		super(message);
	}
}
