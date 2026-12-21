package com.traceflow.traceflow.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.traceflow.traceflow.dto.apikey.ApiKeyResponse;
import com.traceflow.traceflow.dto.apikey.CreateApiKeyRequest;
import com.traceflow.traceflow.dto.apikey.CreatedApiKeyResponse;
import com.traceflow.traceflow.service.ApiKeyService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

/**
 * Controller para gerenciamento de API Keys de ingestão de monitoramento.
 */
@RestController
@RequestMapping("/api/api-keys")
@RequiredArgsConstructor
@Tag(name = "API Keys", description = "Geração, listagem e revogação de chaves de ingestão")
public class ApiKeyController {

	private final ApiKeyService apiKeyService;

	@PostMapping
	@Operation(summary = "Gerar uma nova API Key")
	public ResponseEntity<CreatedApiKeyResponse> create(@Valid @RequestBody CreateApiKeyRequest request) {
		CreatedApiKeyResponse created = apiKeyService.create(request.name(), null);
		return ResponseEntity.status(HttpStatus.CREATED).body(created);
	}

	@GetMapping
	@Operation(summary = "Listar API Keys cadastradas")
	public ResponseEntity<List<ApiKeyResponse>> listAll() {
		return ResponseEntity.ok(apiKeyService.listAll());
	}

	@DeleteMapping("/{uuid}")
	@Operation(summary = "Revogar uma API Key")
	public ResponseEntity<Void> revoke(@PathVariable UUID uuid) {
		if (!apiKeyService.revoke(uuid)) {
			return ResponseEntity.notFound().build();
		}

		return ResponseEntity.noContent().build();
	}
}
