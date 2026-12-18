package com.traceflow.traceflow.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.traceflow.traceflow.dto.ErrorResponse;
import com.traceflow.traceflow.dto.PageResponse;
import com.traceflow.traceflow.dto.visitordevice.VisitorDeviceResponse;
import com.traceflow.traceflow.service.VisitorDeviceService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

/**
 * Endpoints REST para consulta de dispositivos visitantes do TraceFlow.
 */
@RestController
@RequestMapping("/api/visitor-devices")
@RequiredArgsConstructor
@Tag(name = "Dispositivos Visitantes", description = "Operações de consulta de dispositivos visitantes registrados")
public class VisitorDeviceController {

	private final VisitorDeviceService visitorDevices;

	/**
	 * Lista dispositivos visitantes de forma paginada e filtrada.
	 */
	@GetMapping
	@Operation(
		summary = "Listar dispositivos visitantes",
		description = "Retorna os dispositivos visitantes registrados de forma paginada com filtros opcionais."
	)
	@ApiResponses({
		@ApiResponse(
			responseCode = "200",
			description = "Página de dispositivos retornada com sucesso",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = PageResponse.class))
		),
		@ApiResponse(
			responseCode = "400",
			description = "Parâmetros de paginação ou filtro inválidos",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
		)
	})
	public ResponseEntity<PageResponse<VisitorDeviceResponse>> index(
		@RequestParam(required = false) Integer page,
		@RequestParam(required = false) Integer size,
		@RequestParam(required = false) String sort,
		@RequestParam(required = false) UUID userId,
		@RequestParam(required = false) String deviceToken
	) {
		return ResponseEntity.ok(visitorDevices.index(page, size, sort, userId, deviceToken));
	}

	/**
	 * Busca os detalhes de um dispositivo visitante pelo UUID.
	 */
	@GetMapping("/{uuid}")
	@Operation(
		summary = "Consultar dispositivo visitante",
		description = "Retorna os dados de um dispositivo visitante específico identificado pelo UUID."
	)
	@ApiResponses({
		@ApiResponse(
			responseCode = "200",
			description = "Dispositivo visitante encontrado",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = VisitorDeviceResponse.class))
		),
		@ApiResponse(
			responseCode = "400",
			description = "UUID inválido",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
		),
		@ApiResponse(
			responseCode = "404",
			description = "Dispositivo visitante não encontrado",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
		)
	})
	public ResponseEntity<VisitorDeviceResponse> show(
		@Parameter(description = "UUID do dispositivo visitante", required = true)
		@PathVariable UUID uuid
	) {
		return ResponseEntity.ok(visitorDevices.show(uuid));
	}
}
