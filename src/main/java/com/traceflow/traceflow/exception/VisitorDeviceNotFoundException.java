package com.traceflow.traceflow.exception;

import java.util.UUID;

/**
 * Exceção de domínio lançada quando um dispositivo visitante não é encontrado pelo UUID informado.
 */
public class VisitorDeviceNotFoundException extends RuntimeException {

	public VisitorDeviceNotFoundException(UUID uuid) {
		super("Dispositivo visitante não encontrado para o UUID: " + uuid);
	}
}
