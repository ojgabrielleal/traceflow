package com.traceflow.traceflow.controller;

import java.time.Instant;
import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.traceflow.traceflow.dto.ErrorResponse;
import com.traceflow.traceflow.dto.PageResponse;
import com.traceflow.traceflow.dto.monitoringevent.MonitoringEventRequest;
import com.traceflow.traceflow.dto.monitoringevent.MonitoringEventResponse;
import com.traceflow.traceflow.dto.monitoringevent.MonitoringMetricsResponse;
import com.traceflow.traceflow.service.ClientIpExtractor;
import com.traceflow.traceflow.service.MonitoringEventService;

import jakarta.servlet.http.HttpServletRequest;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

/**
 * Endpoints REST para eventos de monitoramento do TraceFlow.
 */
@RestController
@RequestMapping("/api/monitoring-events")
@RequiredArgsConstructor
@Tag(name = "Eventos de Monitoramento", description = "Operações de consulta e registro de eventos de monitoramento")
public class MonitoringEventController {

	private final MonitoringEventService monitoringEvents;

	/**
	 * Lista eventos de monitoramento registrados de forma paginada e filtrada.
	 */
	@GetMapping
	@Operation(
		summary = "Listar eventos de monitoramento",
		description = "Retorna os eventos de monitoramento registrados de forma paginada com suporte a filtros opcionais."
	)
	@ApiResponses({
		@ApiResponse(
			responseCode = "200",
			description = "Página de eventos retornada com sucesso",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = PageResponse.class))
		),
		@ApiResponse(
			responseCode = "400",
			description = "Parâmetros de paginação ou filtro inválidos",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
		)
	})
	public ResponseEntity<PageResponse<MonitoringEventResponse>> index(
		@RequestParam(required = false) Integer page,
		@RequestParam(required = false) Integer size,
		@RequestParam(required = false) String sort,
		@RequestParam(required = false) String eventType,
		@RequestParam(required = false) UUID visitorDeviceId,
		@RequestParam(required = false) String sessionId,
		@RequestParam(required = false) Instant startDate,
		@RequestParam(required = false) Instant endDate
	) {
		return ResponseEntity.ok(
			monitoringEvents.index(page, size, sort, eventType, visitorDeviceId, sessionId, startDate, endDate)
		);
	}

	/**
	 * Retorna métricas agregadas de monitoramento no período informado.
	 */
	@GetMapping("/metrics")
	@Operation(
		summary = "Consultar métricas de monitoramento",
		description = "Retorna totais de eventos, dispositivos únicos, sessões, contagem por tipo e páginas mais acessadas."
	)
	@ApiResponses({
		@ApiResponse(
			responseCode = "200",
			description = "Métricas retornadas com sucesso",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = MonitoringMetricsResponse.class))
		),
		@ApiResponse(
			responseCode = "400",
			description = "Intervalo de datas inválido",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
		)
	})
	public ResponseEntity<MonitoringMetricsResponse> metrics(
		@RequestParam(required = false) Instant startDate,
		@RequestParam(required = false) Instant endDate
	) {
		return ResponseEntity.ok(monitoringEvents.metrics(startDate, endDate));
	}

	/**
	 * Registra um novo evento de monitoramento, cadastrando o visitante automaticamente se necessário.
	 */
	@PostMapping
	@Operation(
		summary = "Registrar evento de monitoramento",
		description = "Registra um novo evento de monitoramento vinculado a um dispositivo visitante, cadastrando o visitante automaticamente caso ainda não exista."
	)
	@Parameter(
		name = "X-API-Key",
		in = ParameterIn.HEADER,
		required = true,
		description = "Chave de API para ingestão de eventos de monitoramento"
	)
	@ApiResponses({
		@ApiResponse(
			responseCode = "201",
			description = "Evento de monitoramento registrado com sucesso",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = MonitoringEventResponse.class))
		),
		@ApiResponse(
			responseCode = "400",
			description = "Dados do evento ou do visitante inválidos ou payload malformado",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
		),
		@ApiResponse(
			responseCode = "401",
			description = "API Key ausente ou inválida",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
		),
		@ApiResponse(
			responseCode = "429",
			description = "Limite de requisições excedido",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
		)
	})
	public ResponseEntity<MonitoringEventResponse> store(
		@RequestBody MonitoringEventRequest payload,
		HttpServletRequest httpRequest
	) {
		String clientIp = ClientIpExtractor.extract(httpRequest);
		String userAgent = httpRequest.getHeader(HttpHeaders.USER_AGENT);

		return ResponseEntity.status(HttpStatus.CREATED)
			.body(monitoringEvents.store(payload, clientIp, userAgent));
	}
}
