package com.traceflow.traceflow.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Payload padronizado de erro retornado pelos endpoints REST.
 */
@Schema(description = "Payload padronizado de erro retornado pela API")
public record ErrorResponse(
	@Schema(description = "Código de status HTTP", example = "400")
	int status,
	@Schema(description = "Descrição padrão do status HTTP", example = "Bad Request")
	String error,
	@Schema(description = "Mensagem detalhada do erro", example = "Dados inválidos na requisição")
	String message
) {}
