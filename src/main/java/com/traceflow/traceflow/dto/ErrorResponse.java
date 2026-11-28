package com.traceflow.traceflow.dto;

/**
 * Payload padronizado de erro retornado pelos endpoints REST.
 */
public record ErrorResponse(
	int status,
	String error,
	String message
) {
}
