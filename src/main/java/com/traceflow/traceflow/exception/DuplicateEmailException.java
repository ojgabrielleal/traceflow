package com.traceflow.traceflow.exception;

/**
 * Exceção lançada ao tentar cadastrar ou atualizar um usuário com e-mail já utilizado.
 */
public class DuplicateEmailException extends RuntimeException {

	public DuplicateEmailException(String email) {
		super("E-mail já cadastrado: " + email);
	}
}
