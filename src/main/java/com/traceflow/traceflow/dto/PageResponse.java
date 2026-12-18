package com.traceflow.traceflow.dto;

import java.util.List;

import org.springframework.data.domain.Page;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Payload padronizado para respostas paginadas da API.
 */
@Schema(description = "Resposta paginada padronizada da API")
public record PageResponse<T>(
	@Schema(description = "Itens da página atual")
	List<T> content,
	@Schema(description = "Índice da página atual (base 0)", example = "0")
	int page,
	@Schema(description = "Tamanho da página", example = "20")
	int size,
	@Schema(description = "Total de registros encontrados", example = "125")
	long totalElements,
	@Schema(description = "Total de páginas disponíveis", example = "7")
	int totalPages,
	@Schema(description = "Indica se é a primeira página", example = "true")
	boolean first,
	@Schema(description = "Indica se é a última página", example = "false")
	boolean last
) {

	public static <T> PageResponse<T> from(Page<T> page) {
		return new PageResponse<>(
			page.getContent(),
			page.getNumber(),
			page.getSize(),
			page.getTotalElements(),
			page.getTotalPages(),
			page.isFirst(),
			page.isLast()
		);
	}
}
