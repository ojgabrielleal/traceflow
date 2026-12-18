package com.traceflow.traceflow.service.validations;

import java.time.Instant;
import java.util.Set;
import java.util.function.Function;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/**
 * Utilitário de validação e construção de {@link Pageable} e intervalos de data para listagens paginadas.
 */
public final class PaginationUtils {

	public static final int DEFAULT_PAGE = 0;
	public static final int DEFAULT_SIZE = 20;
	public static final int MAX_SIZE = 100;

	private PaginationUtils() {}

	public static Pageable buildPageable(
		Integer page,
		Integer size,
		String sort,
		Set<String> allowedSortFields,
		String defaultSortField,
		Function<String, RuntimeException> exceptionFactory
	) {
		int resolvedPage = page != null ? page : DEFAULT_PAGE;
		int resolvedSize = size != null ? size : DEFAULT_SIZE;

		if (resolvedPage < 0) {
			throw exceptionFactory.apply("Parâmetro 'page' deve ser maior ou igual a 0");
		}

		if (resolvedSize <= 0 || resolvedSize > MAX_SIZE) {
			throw exceptionFactory.apply("Parâmetro 'size' deve estar entre 1 e " + MAX_SIZE);
		}

		Sort resolvedSort = parseSort(sort, allowedSortFields, defaultSortField, exceptionFactory);

		return PageRequest.of(resolvedPage, resolvedSize, resolvedSort);
	}

	public static void validateDateRange(
		Instant startDate,
		Instant endDate,
		Function<String, RuntimeException> exceptionFactory
	) {
		if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
			throw exceptionFactory.apply("Parâmetro 'startDate' não pode ser posterior a 'endDate'");
		}
	}

	private static Sort parseSort(
		String sort,
		Set<String> allowedSortFields,
		String defaultSortField,
		Function<String, RuntimeException> exceptionFactory
	) {
		if (sort == null || sort.isBlank()) {
			return Sort.by(Sort.Direction.DESC, defaultSortField);
		}

		String[] parts = sort.trim().split(",");
		String field = parts[0].trim();

		if (!allowedSortFields.contains(field)) {
			throw exceptionFactory.apply("Campo de ordenação inválido: " + field);
		}

		Sort.Direction direction = Sort.Direction.DESC;

		if (parts.length > 1 && !parts[1].isBlank()) {
			String rawDirection = parts[1].trim();

			if ("asc".equalsIgnoreCase(rawDirection)) {
				direction = Sort.Direction.ASC;
			} else if ("desc".equalsIgnoreCase(rawDirection)) {
				direction = Sort.Direction.DESC;
			} else {
				throw exceptionFactory.apply("Direção de ordenação inválida: " + rawDirection);
			}
		}

		return Sort.by(direction, field);
	}
}
