package com.traceflow.traceflow.service;

import java.util.List;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.traceflow.traceflow.dto.user.UserRequest;
import com.traceflow.traceflow.dto.user.UserResponse;
import com.traceflow.traceflow.entity.User;
import com.traceflow.traceflow.entity.UserStatus;
import com.traceflow.traceflow.exception.DuplicateEmailException;
import com.traceflow.traceflow.exception.UserNotFoundException;
import com.traceflow.traceflow.mapper.UserMapper;
import com.traceflow.traceflow.repository.UserRepository;
import com.traceflow.traceflow.service.validations.UserValidation;

import lombok.RequiredArgsConstructor;

/**
 * Camada de serviço responsável pelas operações CRUD de usuários.
 */
@Service
@RequiredArgsConstructor
public class UserService {

	private final UserRepository userRepository;
	private final UserMapper userMapper;
	private final UserValidation userValidation;
	private final PasswordEncoder passwordEncoder;

	/**
	 * Lista todos os usuários cadastrados sem expor dados sensíveis.
	 */
	public List<UserResponse> index() {
		return userRepository.findAll().stream()
			.map(userMapper::toResponse)
			.toList();
	}

	/**
	 * Cria um novo usuário com status inicial {@link UserStatus#ACTIVE}.
	 */
	public UserResponse store(UserRequest request) {
		userValidation.validateCreateRequest(request);

		if (userRepository.existsByEmail(request.email())) {
			throw new DuplicateEmailException(request.email());
		}

		User user = userMapper.toEntity(request);
		user.setPassword(passwordEncoder.encode(request.password()));

		return userMapper.toResponse(userRepository.save(user));
	}

	/**
	 * Atualiza os dados permitidos de um usuário identificado por {@code uuid}.
	 */
	public UserResponse update(UUID uuid, UserRequest request) {
		userValidation.validateUpdateRequest(uuid, request);

		User existing = findUserOrThrow(uuid);
		userRepository.findByEmail(request.email())
			.filter(found -> !found.getUuid().equals(uuid))
			.ifPresent(found -> {
				throw new DuplicateEmailException(request.email());
			});

		userMapper.toEntity(request, existing);

		return userMapper.toResponse(userRepository.save(existing));
	}

	/**
	 * Realiza a exclusão lógica de um usuário alterando seu status para {@link UserStatus#INACTIVE}.
	 */
	public void delete(UUID uuid) {
		userValidation.validateUuid(uuid);

		User existing = findUserOrThrow(uuid);
		existing.setStatus(UserStatus.INACTIVE);
		userRepository.save(existing);
	}

	private User findUserOrThrow(UUID uuid) {
		return userRepository.findByUuid(uuid)
			.orElseThrow(() -> new UserNotFoundException(uuid));
	}
}
