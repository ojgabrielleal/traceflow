package com.traceflow.traceflow.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.traceflow.traceflow.dto.CreateUserRequest;
import com.traceflow.traceflow.dto.UpdateUserRequest;
import com.traceflow.traceflow.dto.UserResponse;
import com.traceflow.traceflow.service.UserService;

import lombok.RequiredArgsConstructor;

/**
 * Endpoints REST de usuários do TraceFlow.
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

	private final UserService users;

	/**
	 * Lista usuários cadastrados.
	 */
	@GetMapping
	public ResponseEntity<List<UserResponse>> index() {
		return ResponseEntity.ok(users.index());
	}

	/**
	 * Cadastra um novo usuário no TraceFlow.
	 */
	@PostMapping
	public ResponseEntity<UserResponse> store(@RequestBody CreateUserRequest payload) {
		return ResponseEntity.status(HttpStatus.CREATED).body(users.store(payload));
	}

	/**
	 * Atualiza os dados cadastrais de um usuário pelo UUID.
	 */
	@PutMapping("/{uuid}")
	public ResponseEntity<UserResponse> update(
		@PathVariable UUID uuid,
		@RequestBody UpdateUserRequest payload
	) {
		return ResponseEntity.ok(users.update(uuid, payload));
	}

	/**
	 * Desativa logicamente um usuário pelo UUID.
	 */
	@DeleteMapping("/{uuid}")
	public ResponseEntity<Void> delete(@PathVariable UUID uuid) {
		users.delete(uuid);
		return ResponseEntity.noContent().build();
	}
}
