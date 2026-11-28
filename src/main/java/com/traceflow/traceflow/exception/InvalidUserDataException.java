package com.traceflow.traceflow.exception;

/**
 * Exceção lançada quando os dados informados para usuário são inválidos.
 */
public class InvalidUserDataException extends RuntimeException {

	public InvalidUserDataException(String message) {
		super(message);
	}
}
