package com.traceflow.traceflow.exception;

/**
 * Exceção lançada quando os dados de um dispositivo visitante são inválidos.
 */
public class InvalidVisitorDeviceDataException extends RuntimeException {

	public InvalidVisitorDeviceDataException(String message) {
		super(message);
	}
}
