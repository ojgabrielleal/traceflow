package com.traceflow.traceflow.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.traceflow.traceflow.dto.PageResponse;
import com.traceflow.traceflow.dto.user.ChangePasswordRequest;
import com.traceflow.traceflow.dto.user.UserRequest;
import com.traceflow.traceflow.dto.user.UserResponse;
import com.traceflow.traceflow.entity.User;
import com.traceflow.traceflow.entity.UserStatus;
import com.traceflow.traceflow.exception.DuplicateEmailException;
import com.traceflow.traceflow.exception.InvalidCredentialsException;
import com.traceflow.traceflow.exception.InvalidUserDataException;
import com.traceflow.traceflow.exception.UserNotFoundException;
import com.traceflow.traceflow.mapper.UserMapper;
import com.traceflow.traceflow.repository.UserRepository;
import com.traceflow.traceflow.service.validations.PaginationUtils;
import com.traceflow.traceflow.service.validations.UserValidation;

import jakarta.persistence.criteria.Predicate;

import lombok.RequiredArgsConstructor;

/**
 * Camada de serviço responsável pelas operações CRUD de usuários.
 */
@Service
@RequiredArgsConstructor
public class UserService {

	private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("createdAt", "email", "firstName", "lastName", "status");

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
	 * Lista usuários cadastrados de forma paginada e filtrada.
	 */
	public PageResponse<UserResponse> index(
		Integer page,
		Integer size,
		String sort,
		UserStatus status,
		String search
	) {
		Pageable pageable = PaginationUtils.buildPageable(
			page,
			size,
			sort,
			ALLOWED_SORT_FIELDS,
			"createdAt",
			InvalidUserDataException::new
		);

		Specification<User> specification = buildFilterSpecification(status, search);

		Page<UserResponse> resultPage = userRepository.findAll(specification, pageable)
			.map(userMapper::toResponse);

		return PageResponse.from(resultPage);
	}

	private Specification<User> buildFilterSpecification(UserStatus status, String search) {
		return (root, query, cb) -> {
			List<Predicate> predicates = new ArrayList<>();

			if (status != null) {
				predicates.add(cb.equal(root.get("status"), status));
			}

			if (search != null && !search.isBlank()) {
				String pattern = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";

				predicates.add(
					cb.or(
						cb.like(cb.lower(root.get("email")), pattern),
						cb.like(cb.lower(root.get("firstName")), pattern),
						cb.like(cb.lower(root.get("lastName")), pattern)
					)
				);
			}

			return cb.and(predicates.toArray(new Predicate[0]));
		};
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
	 * Altera a senha de um usuário autenticado após validar a senha atual.
	 */
	public void changePassword(UUID uuid, ChangePasswordRequest request) {
		userValidation.validateChangePasswordRequest(uuid, request);

		User existing = findUserOrThrow(uuid);

		if (!passwordEncoder.matches(request.currentPassword(), existing.getPassword())) {
			throw new InvalidCredentialsException("Senha atual inválida");
		}

		existing.setPassword(passwordEncoder.encode(request.newPassword()));
		userRepository.save(existing);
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
