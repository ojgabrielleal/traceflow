package com.traceflow.traceflow.exception;

/**
 * Exceção lançada quando os dados de um evento de monitoramento são inválidos.
 */
public class InvalidMonitoringEventDataException extends RuntimeException {

	public InvalidMonitoringEventDataException(String message) {
		super(message);
	}
}
