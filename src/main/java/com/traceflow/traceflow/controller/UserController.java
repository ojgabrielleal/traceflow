package com.traceflow.traceflow.controller;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.traceflow.traceflow.dto.ErrorResponse;
import com.traceflow.traceflow.dto.PageResponse;
import com.traceflow.traceflow.dto.user.ChangePasswordRequest;
import com.traceflow.traceflow.dto.user.UserRequest;
import com.traceflow.traceflow.dto.user.UserResponse;
import com.traceflow.traceflow.entity.UserStatus;
import com.traceflow.traceflow.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

/**
 * Endpoints REST de usuários do TraceFlow.
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Usuários", description = "Operações de gerenciamento de usuários do TraceFlow")
public class UserController {

	private final UserService users;

	/**
	 * Lista usuários cadastrados de forma paginada e filtrada.
	 */
	@GetMapping
	@Operation(
		summary = "Listar usuários",
		description = "Retorna os usuários cadastrados no TraceFlow de forma paginada com suporte a filtros opcionais."
	)
	@ApiResponses({
		@ApiResponse(
			responseCode = "200",
			description = "Página de usuários retornada com sucesso",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = PageResponse.class))
		),
		@ApiResponse(
			responseCode = "400",
			description = "Parâmetros de paginação ou filtro inválidos",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
		)
	})
	public ResponseEntity<PageResponse<UserResponse>> index(
		@RequestParam(required = false) Integer page,
		@RequestParam(required = false) Integer size,
		@RequestParam(required = false) String sort,
		@RequestParam(required = false) UserStatus status,
		@RequestParam(required = false) String search
	) {
		return ResponseEntity.ok(users.index(page, size, sort, status, search));
	}

	/**
	 * Cadastra um novo usuário no TraceFlow.
	 */
	@PostMapping
	@Operation(
		summary = "Cadastrar usuário",
		description = "Cria um novo usuário no TraceFlow a partir dos dados informados."
	)
	@ApiResponses({
		@ApiResponse(
			responseCode = "201",
			description = "Usuário cadastrado com sucesso",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class))
		),
		@ApiResponse(
			responseCode = "400",
			description = "Dados de entrada inválidos ou payload malformado",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
		),
		@ApiResponse(
			responseCode = "409",
			description = "E-mail já cadastrado",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
		)
	})
	public ResponseEntity<UserResponse> store(@RequestBody UserRequest payload) {
		return ResponseEntity.status(HttpStatus.CREATED).body(users.store(payload));
	}

	/**
	 * Atualiza os dados cadastrais de um usuário pelo UUID.
	 */
	@PutMapping("/{uuid}")
	@Operation(
		summary = "Atualizar usuário",
		description = "Atualiza os dados cadastrais de um usuário existente identificado pelo UUID."
	)
	@ApiResponses({
		@ApiResponse(
			responseCode = "200",
			description = "Usuário atualizado com sucesso",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = UserResponse.class))
		),
		@ApiResponse(
			responseCode = "400",
			description = "UUID inválido, dados inválidos ou payload malformado",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
		),
		@ApiResponse(
			responseCode = "404",
			description = "Usuário não encontrado",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
		),
		@ApiResponse(
			responseCode = "409",
			description = "E-mail já cadastrado para outro usuário",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
		)
	})
	public ResponseEntity<UserResponse> update(
		@Parameter(description = "UUID do usuário", example = "550e8400-e29b-41d4-a716-446655440000")
		@PathVariable UUID uuid,
		@RequestBody UserRequest payload
	) {
		return ResponseEntity.ok(users.update(uuid, payload));
	}

	/**
	 * Desativa logicamente um usuário pelo UUID.
	 */
	@DeleteMapping("/{uuid}")
	@Operation(
		summary = "Desativar usuário",
		description = "Desativa logicamente um usuário existente identificado pelo UUID."
	)
	@ApiResponses({
		@ApiResponse(
			responseCode = "204",
			description = "Usuário desativado com sucesso",
			content = @Content
		),
		@ApiResponse(
			responseCode = "400",
			description = "UUID inválido",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
		),
		@ApiResponse(
			responseCode = "404",
			description = "Usuário não encontrado",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
		)
	})
	public ResponseEntity<Void> delete(
		@Parameter(description = "UUID do usuário", example = "550e8400-e29b-41d4-a716-446655440000")
		@PathVariable UUID uuid
	) {
		users.delete(uuid);
		return ResponseEntity.noContent().build();
	}

	/**
	 * Altera a senha de um usuário autenticado.
	 */
	@PatchMapping("/{uuid}/password")
	@Operation(
		summary = "Alterar senha do usuário",
		description = "Valida a senha atual e atualiza a senha do usuário identificado pelo UUID."
	)
	@ApiResponses({
		@ApiResponse(
			responseCode = "204",
			description = "Senha alterada com sucesso",
			content = @Content
		),
		@ApiResponse(
			responseCode = "400",
			description = "UUID ou payload inválido",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
		),
		@ApiResponse(
			responseCode = "401",
			description = "Senha atual inválida",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
		),
		@ApiResponse(
			responseCode = "404",
			description = "Usuário não encontrado",
			content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
		)
	})
	public ResponseEntity<Void> changePassword(
		@Parameter(description = "UUID do usuário", example = "550e8400-e29b-41d4-a716-446655440000")
		@PathVariable UUID uuid,
		@RequestBody ChangePasswordRequest payload
	) {
		users.changePassword(uuid, payload);
		return ResponseEntity.noContent().build();
	}
}
