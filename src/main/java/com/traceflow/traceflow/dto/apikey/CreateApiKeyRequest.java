package com.traceflow.traceflow.dto.apikey;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request para criação de uma nova API Key.
 */
public record CreateApiKeyRequest(
	@NotBlank(message = "Nome da API Key é obrigatório")
	@Size(max = 100, message = "Nome deve ter no máximo 100 caracteres")
	String name
) {}
