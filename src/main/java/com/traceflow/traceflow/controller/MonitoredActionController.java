package com.traceflow.traceflow.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.traceflow.traceflow.dto.action.CreateMonitoredActionRequest;
import com.traceflow.traceflow.dto.action.MonitoredActionResponse;
import com.traceflow.traceflow.dto.action.SdkMonitoredActionResponse;
import com.traceflow.traceflow.dto.action.UpdateMonitoredActionRequest;
import com.traceflow.traceflow.service.MonitoredActionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * Controller para gerenciamento de ações monitoradas pelo painel e leitura pelo SDK.
 */
@RestController
@RequestMapping("/api/monitored-actions")
@RequiredArgsConstructor
@Tag(name = "Monitored Actions", description = "Configuração de ações e elementos monitorados remotamente pelo SDK")
public class MonitoredActionController {

	private final MonitoredActionService monitoredActionService;

	@PostMapping
	@Operation(summary = "Criar uma ação monitorada")
	public ResponseEntity<MonitoredActionResponse> create(@Valid @RequestBody CreateMonitoredActionRequest request) {
		MonitoredActionResponse created = monitoredActionService.create(request);
		return ResponseEntity.status(HttpStatus.CREATED).body(created);
	}

	@GetMapping
	@Operation(summary = "Listar ações monitoradas")
	public ResponseEntity<Page<MonitoredActionResponse>> list(
		@RequestParam(required = false) UUID apiKeyId,
		@PageableDefault(size = 20) Pageable pageable
	) {
		return ResponseEntity.ok(monitoredActionService.list(apiKeyId, pageable));
	}

	@GetMapping("/sdk")
	@Operation(summary = "Listar ações monitoradas ativas para o SDK via X-API-Key")
	public ResponseEntity<List<SdkMonitoredActionResponse>> listForSdk(
		@RequestHeader(name = "X-API-Key", required = false) String apiKey
	) {
		return monitoredActionService.listActiveForSdk(apiKey)
			.map(ResponseEntity::ok)
			.orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
	}

	@GetMapping("/{uuid}")
	@Operation(summary = "Buscar uma ação monitorada pelo UUID")
	public ResponseEntity<MonitoredActionResponse> findByUuid(@PathVariable UUID uuid) {
		return monitoredActionService.findByUuid(uuid)
			.map(ResponseEntity::ok)
			.orElseGet(() -> ResponseEntity.notFound().build());
	}

	@PutMapping("/{uuid}")
	@Operation(summary = "Atualizar uma ação monitorada")
	public ResponseEntity<MonitoredActionResponse> update(
		@PathVariable UUID uuid,
		@Valid @RequestBody UpdateMonitoredActionRequest request
	) {
		return monitoredActionService.update(uuid, request)
			.map(ResponseEntity::ok)
			.orElseGet(() -> ResponseEntity.notFound().build());
	}

	@PatchMapping("/{uuid}/status")
	@Operation(summary = "Ativar ou desativar uma ação monitorada")
	public ResponseEntity<MonitoredActionResponse> updateStatus(
		@PathVariable UUID uuid,
		@RequestParam boolean active
	) {
		return monitoredActionService.updateActive(uuid, active)
			.map(ResponseEntity::ok)
			.orElseGet(() -> ResponseEntity.notFound().build());
	}

	@DeleteMapping("/{uuid}")
	@Operation(summary = "Excluir uma ação monitorada")
	public ResponseEntity<Void> delete(@PathVariable UUID uuid) {
		if (!monitoredActionService.delete(uuid)) {
			return ResponseEntity.notFound().build();
		}

		return ResponseEntity.noContent().build();
	}
}
