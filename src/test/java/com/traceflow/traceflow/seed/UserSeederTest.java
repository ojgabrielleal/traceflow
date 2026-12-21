package com.traceflow.traceflow.seed;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.traceflow.traceflow.entity.User;
import com.traceflow.traceflow.entity.UserStatus;
import com.traceflow.traceflow.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class UserSeederTest {

	@Mock
	private UserRepository userRepository;

	@Mock
	private PasswordEncoder passwordEncoder;

	@InjectMocks
	private UserSeeder userSeeder;

	@Test
	void shouldCreateDefaultAdminUserWithHashedPasswordWhenNotExists() {
		User savedUser = User.builder()
			.uuid(UUID.randomUUID())
			.email(UserSeeder.DEFAULT_ADMIN_EMAIL)
			.password("hashed-password")
			.firstName("Admin")
			.lastName("TraceFlow")
			.status(UserStatus.ACTIVE)
			.build();

		when(userRepository.findByEmail(UserSeeder.DEFAULT_ADMIN_EMAIL))
			.thenReturn(Optional.empty());
		when(passwordEncoder.encode(UserSeeder.DEFAULT_ADMIN_PASSWORD))
			.thenReturn("hashed-password");
		when(userRepository.save(any(User.class)))
			.thenReturn(savedUser);

		User result = userSeeder.seed();

		ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
		verify(userRepository).save(userCaptor.capture());

		User persisted = userCaptor.getValue();
		assertEquals(UserSeeder.DEFAULT_ADMIN_EMAIL, persisted.getEmail());
		assertEquals("hashed-password", persisted.getPassword());
		assertEquals(UserStatus.ACTIVE, persisted.getStatus());
		assertEquals(savedUser.getUuid(), result.getUuid());
	}

	@Test
	void shouldSkipCreationWhenDefaultAdminUserAlreadyExists() {
		User existingUser = User.builder()
			.uuid(UUID.randomUUID())
			.email(UserSeeder.DEFAULT_ADMIN_EMAIL)
			.password("existing-hash")
			.firstName("Admin")
			.lastName("TraceFlow")
			.status(UserStatus.ACTIVE)
			.build();

		when(userRepository.findByEmail(UserSeeder.DEFAULT_ADMIN_EMAIL))
			.thenReturn(Optional.of(existingUser));

		User result = userSeeder.seed();

		verify(passwordEncoder, never()).encode(any());
		verify(userRepository, never()).save(any());
		assertEquals(existingUser.getUuid(), result.getUuid());
	}
}
