package com.traceflow.traceflow.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.traceflow.traceflow.dto.user.UserRequest;
import com.traceflow.traceflow.dto.user.UserResponse;
import com.traceflow.traceflow.entity.User;
import com.traceflow.traceflow.entity.UserStatus;
import com.traceflow.traceflow.exception.DuplicateEmailException;
import com.traceflow.traceflow.exception.InvalidUserDataException;
import com.traceflow.traceflow.exception.UserNotFoundException;
import com.traceflow.traceflow.factory.UserFactory;
import com.traceflow.traceflow.mapper.UserMapper;
import com.traceflow.traceflow.repository.UserRepository;
import com.traceflow.traceflow.service.validations.UserValidation;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

	@Mock
	private UserRepository userRepository;

	@Mock
	private PasswordEncoder passwordEncoder;

	@Spy
	private UserMapper userMapper = new UserMapper();

	@Spy
	private UserValidation userValidation = new UserValidation();

	@InjectMocks
	private UserService userService;

	@Test
	void indexShouldReturnAllUsersMappedToUserResponse() {
		UUID uuid1 = UUID.randomUUID();
		UUID uuid2 = UUID.randomUUID();
		Instant now = Instant.now();

		User first = User.builder()
			.id(1L)
			.uuid(uuid1)
			.email("alice@traceflow.com")
			.password("secret-1")
			.firstName("Alice")
			.lastName("Silva")
			.status(UserStatus.ACTIVE)
			.createdAt(now)
			.updatedAt(now)
			.build();

		User second = User.builder()
			.id(2L)
			.uuid(uuid2)
			.email("bruno@traceflow.com")
			.password("secret-2")
			.firstName("Bruno")
			.lastName("Costa")
			.status(UserStatus.INACTIVE)
			.createdAt(now)
			.updatedAt(now)
			.build();

		when(userRepository.findAll())
			.thenReturn(List.of(first, second));

		List<UserResponse> result = userService.index();

		assertThat(result).hasSize(2);
		assertThat(result.get(0)).satisfies(response -> {
			assertThat(response.uuid()).isEqualTo(uuid1);
			assertThat(response.email()).isEqualTo("alice@traceflow.com");
			assertThat(response.firstName()).isEqualTo("Alice");
			assertThat(response.lastName()).isEqualTo("Silva");
			assertThat(response.status()).isEqualTo(UserStatus.ACTIVE);
			assertThat(response.createdAt()).isEqualTo(now);
			assertThat(response.updatedAt()).isEqualTo(now);
		});
		assertThat(result.get(1).uuid()).isEqualTo(uuid2);
		assertThat(result.get(1).status()).isEqualTo(UserStatus.INACTIVE);
		verify(userRepository).findAll();
		verify(userMapper).toResponse(first);
		verify(userMapper).toResponse(second);
	}

	@Test
	void storeShouldPersistUserWithDefaultActiveStatusAndReturnResponse() {
		UserRequest request = UserFactory.userRequest(
			"carla@traceflow.com",
			"strong-pass",
			"Carla",
			"Mendes",
			UserStatus.INACTIVE
		);
		UUID generatedUuid = UUID.randomUUID();
		Instant now = Instant.now();

		when(userRepository.existsByEmail("carla@traceflow.com"))
			.thenReturn(false);

		when(passwordEncoder.encode("strong-pass"))
			.thenReturn("$2a$10$hashedPassword");

		when(userRepository.save(any(User.class)))
			.thenAnswer(invocation -> {
				User user = invocation.getArgument(0);
				user.setId(10L);
				user.setUuid(generatedUuid);
				user.setCreatedAt(now);
				user.setUpdatedAt(now);
				return user;
			});

		UserResponse response = userService.store(request);

		ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
		verify(userRepository).save(userCaptor.capture());

		User savedEntity = userCaptor.getValue();
		assertThat(savedEntity.getEmail()).isEqualTo("carla@traceflow.com");
		assertThat(savedEntity.getPassword()).isEqualTo("$2a$10$hashedPassword");
		assertThat(savedEntity.getPassword()).isNotEqualTo("strong-pass");
		assertThat(savedEntity.getFirstName()).isEqualTo("Carla");
		assertThat(savedEntity.getLastName()).isEqualTo("Mendes");
		assertThat(savedEntity.getStatus()).isEqualTo(UserStatus.ACTIVE);

		assertThat(response.uuid()).isEqualTo(generatedUuid);
		assertThat(response.email()).isEqualTo("carla@traceflow.com");
		assertThat(response.firstName()).isEqualTo("Carla");
		assertThat(response.lastName()).isEqualTo("Mendes");
		assertThat(response.status()).isEqualTo(UserStatus.ACTIVE);
		assertThat(response.createdAt()).isEqualTo(now);
		assertThat(response.updatedAt()).isEqualTo(now);
		verify(userValidation).validateCreateRequest(request);
		verify(passwordEncoder).encode("strong-pass");
		verify(userMapper).toEntity(request);
		verify(userMapper).toResponse(savedEntity);
	}

	@Test
	void storeShouldThrowDuplicateEmailExceptionWhenEmailAlreadyExists() {
		UserRequest request = UserFactory.userRequest(
			"dup@traceflow.com",
			"strong-pass",
			"Diego",
			"Lima",
			null
		);

		when(userRepository.existsByEmail("dup@traceflow.com"))
			.thenReturn(true);

		assertThatThrownBy(() -> userService.store(request))
			.isInstanceOf(DuplicateEmailException.class);

		verify(passwordEncoder, never()).encode(anyString());
		verify(userRepository, never()).save(any(User.class));
	}

	@Test
	void storeShouldThrowInvalidUserDataExceptionWhenRequestIsNullOrHasInvalidFields() {
		assertThatThrownBy(() -> userService.store(null))
			.isInstanceOf(InvalidUserDataException.class);

		assertThatThrownBy(() -> userService.store(new UserRequest("", "pass", "Ana", "Paula", null)))
			.isInstanceOf(InvalidUserDataException.class);

		assertThatThrownBy(() -> userService.store(new UserRequest("invalid-email", "pass", "Ana", "Paula", null)))
			.isInstanceOf(InvalidUserDataException.class);

		assertThatThrownBy(() -> userService.store(new UserRequest("ana@traceflow.com", " ", "Ana", "Paula", null)))
			.isInstanceOf(InvalidUserDataException.class);

		assertThatThrownBy(() -> userService.store(new UserRequest("ana@traceflow.com", "pass", null, "Paula", null)))
			.isInstanceOf(InvalidUserDataException.class);

		assertThatThrownBy(() -> userService.store(new UserRequest("ana@traceflow.com", "pass", "Ana", "", null)))
			.isInstanceOf(InvalidUserDataException.class);

		String tooLongEmail = "a".repeat(246) + "@trace.com";
		assertThatThrownBy(() -> userService.store(new UserRequest(tooLongEmail, "pass", "Ana", "Paula", null)))
			.isInstanceOf(InvalidUserDataException.class);

		String tooLongPassword = "p".repeat(256);
		assertThatThrownBy(() -> userService.store(new UserRequest("ana@traceflow.com", tooLongPassword, "Ana", "Paula", null)))
			.isInstanceOf(InvalidUserDataException.class);

		String tooLongName = "n".repeat(101);
		assertThatThrownBy(() -> userService.store(new UserRequest("ana@traceflow.com", "pass", tooLongName, "Paula", null)))
			.isInstanceOf(InvalidUserDataException.class);

		assertThatThrownBy(() -> userService.store(new UserRequest("ana@traceflow.com", "pass", "Ana", tooLongName, null)))
			.isInstanceOf(InvalidUserDataException.class);

		verify(passwordEncoder, never()).encode(anyString());
		verify(userRepository, never()).save(any(User.class));
	}

	@Test
	void updateShouldModifyAllowedFieldsWhenUserExistsAndEmailIsAvailable() {
		UUID userUuid = UUID.randomUUID();
		Instant createdAt = Instant.now().minusSeconds(3600);
		User existing = User.builder()
			.id(5L)
			.uuid(userUuid)
			.email("old@traceflow.com")
			.password("secret")
			.firstName("Old")
			.lastName("Name")
			.status(UserStatus.ACTIVE)
			.createdAt(createdAt)
			.updatedAt(createdAt)
			.build();

		UserRequest request = UserFactory.userRequest(
			"new@traceflow.com",
			null,
			"New",
			"Surname",
			UserStatus.INACTIVE
		);

		when(userRepository.findByUuid(userUuid))
			.thenReturn(Optional.of(existing));

		when(userRepository.findByEmail("new@traceflow.com"))
			.thenReturn(Optional.empty());

		when(userRepository.save(any(User.class)))
			.thenAnswer(invocation -> invocation.getArgument(0));

		UserResponse response = userService.update(userUuid, request);

		assertThat(response.uuid()).isEqualTo(userUuid);
		assertThat(response.email()).isEqualTo("new@traceflow.com");
		assertThat(response.firstName()).isEqualTo("New");
		assertThat(response.lastName()).isEqualTo("Surname");
		assertThat(response.status()).isEqualTo(UserStatus.INACTIVE);
		assertThat(response.createdAt()).isEqualTo(createdAt);
		assertThat(existing.getPassword()).isEqualTo("secret");
		verify(userValidation).validateUpdateRequest(userUuid, request);
		verify(userMapper).toEntity(request, existing);
		verify(userMapper).toResponse(existing);
		verify(userRepository).save(existing);
	}

	@Test
	void updateShouldAllowKeepingSameEmailOfSameUser() {
		UUID userUuid = UUID.randomUUID();
		User existing = User.builder()
			.id(5L)
			.uuid(userUuid)
			.email("same@traceflow.com")
			.password("secret")
			.firstName("Same")
			.lastName("User")
			.status(UserStatus.ACTIVE)
			.build();

		UserRequest request = UserFactory.userRequest(
			"same@traceflow.com",
			null,
			"Updated",
			"User",
			UserStatus.ACTIVE
		);

		when(userRepository.findByUuid(userUuid))
			.thenReturn(Optional.of(existing));

		when(userRepository.findByEmail("same@traceflow.com"))
			.thenReturn(Optional.of(existing));

		when(userRepository.save(any(User.class)))
			.thenAnswer(invocation -> invocation.getArgument(0));

		UserResponse response = userService.update(userUuid, request);

		assertThat(response.email()).isEqualTo("same@traceflow.com");
		assertThat(response.firstName()).isEqualTo("Updated");
		verify(userRepository).save(existing);
	}

	@Test
	void updateShouldThrowUserNotFoundExceptionWhenUuidDoesNotExist() {
		UUID missingUuid = UUID.randomUUID();
		UserRequest request = UserFactory.userRequest(
			"user@traceflow.com",
			null,
			"User",
			"Test",
			UserStatus.ACTIVE
		);

		when(userRepository.findByUuid(missingUuid))
			.thenReturn(Optional.empty());

		assertThatThrownBy(() -> userService.update(missingUuid, request))
			.isInstanceOf(UserNotFoundException.class);

		verify(userRepository, never()).save(any(User.class));
	}

	@Test
	void updateShouldThrowDuplicateEmailExceptionWhenEmailBelongsToAnotherUser() {
		UUID targetUuid = UUID.randomUUID();
		UUID anotherUuid = UUID.randomUUID();

		User targetUser = User.builder()
			.id(1L)
			.uuid(targetUuid)
			.email("target@traceflow.com")
			.password("secret")
			.firstName("Target")
			.lastName("User")
			.status(UserStatus.ACTIVE)
			.build();

		User anotherUser = User.builder()
			.id(2L)
			.uuid(anotherUuid)
			.email("taken@traceflow.com")
			.password("secret")
			.firstName("Other")
			.lastName("User")
			.status(UserStatus.ACTIVE)
			.build();

		UserRequest request = UserFactory.userRequest(
			"taken@traceflow.com",
			null,
			"Target",
			"Updated",
			UserStatus.ACTIVE
		);

		when(userRepository.findByUuid(targetUuid))
			.thenReturn(Optional.of(targetUser));

		when(userRepository.findByEmail("taken@traceflow.com"))
			.thenReturn(Optional.of(anotherUser));

		assertThatThrownBy(() -> userService.update(targetUuid, request))
			.isInstanceOf(DuplicateEmailException.class);

		verify(userRepository, never()).save(any(User.class));
	}

	@Test
	void updateShouldThrowInvalidUserDataExceptionWhenPayloadIsInvalid() {
		UUID userUuid = UUID.randomUUID();

		assertThatThrownBy(() -> userService.update(userUuid, null))
			.isInstanceOf(InvalidUserDataException.class);

		assertThatThrownBy(() -> userService.update(userUuid, new UserRequest("bad-email", null, "Ana", "Paula", UserStatus.ACTIVE)))
			.isInstanceOf(InvalidUserDataException.class);

		assertThatThrownBy(() -> userService.update(userUuid, new UserRequest("ana@traceflow.com", null, "", "Paula", UserStatus.ACTIVE)))
			.isInstanceOf(InvalidUserDataException.class);

		assertThatThrownBy(() -> userService.update(userUuid, new UserRequest("ana@traceflow.com", null, "Ana", " ", UserStatus.ACTIVE)))
			.isInstanceOf(InvalidUserDataException.class);

		assertThatThrownBy(() -> userService.update(userUuid, new UserRequest("ana@traceflow.com", null, "Ana", "Paula", null)))
			.isInstanceOf(InvalidUserDataException.class);

		verify(userRepository, never()).save(any(User.class));
	}

	@Test
	void deleteShouldSetStatusToInactiveAndSaveWhenUserExists() {
		UUID userUuid = UUID.randomUUID();
		User existing = User.builder()
			.id(3L)
			.uuid(userUuid)
			.email("active@traceflow.com")
			.password("secret")
			.firstName("Active")
			.lastName("User")
			.status(UserStatus.ACTIVE)
			.build();

		when(userRepository.findByUuid(userUuid))
			.thenReturn(Optional.of(existing));

		when(userRepository.save(any(User.class)))
			.thenAnswer(invocation -> invocation.getArgument(0));

		userService.delete(userUuid);

		assertThat(existing.getStatus()).isEqualTo(UserStatus.INACTIVE);
		verify(userValidation).validateUuid(userUuid);
		verify(userRepository).save(existing);
	}

	@Test
	void deleteShouldThrowUserNotFoundExceptionWhenUuidDoesNotExist() {
		UUID missingUuid = UUID.randomUUID();

		when(userRepository.findByUuid(missingUuid))
			.thenReturn(Optional.empty());

		assertThatThrownBy(() -> userService.delete(missingUuid))
			.isInstanceOf(UserNotFoundException.class);

		verify(userRepository, never()).save(any(User.class));
	}
}
