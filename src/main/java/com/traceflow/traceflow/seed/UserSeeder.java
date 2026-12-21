package com.traceflow.traceflow.seed;

import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.traceflow.traceflow.entity.User;
import com.traceflow.traceflow.entity.UserStatus;
import com.traceflow.traceflow.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Seeder responsável por garantir a existência do usuário padrão de administração.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class UserSeeder {

	public static final String DEFAULT_ADMIN_EMAIL = "admin@admin.com";
	public static final String DEFAULT_ADMIN_PASSWORD = "admin";

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	public User seed() {
		Optional<User> existingUser = userRepository.findByEmail(DEFAULT_ADMIN_EMAIL);

		if (existingUser.isPresent()) {
			log.debug("UserSeeder: usuário padrão já existe ({}).", DEFAULT_ADMIN_EMAIL);
			return existingUser.get();
		}

		User adminUser = User.builder()
			.email(DEFAULT_ADMIN_EMAIL)
			.password(passwordEncoder.encode(DEFAULT_ADMIN_PASSWORD))
			.firstName("Admin")
			.lastName("TraceFlow")
			.status(UserStatus.ACTIVE)
			.build();

		User savedUser = userRepository.save(adminUser);

		log.info("UserSeeder: usuário padrão criado ({}).", DEFAULT_ADMIN_EMAIL);
		return savedUser;
	}
}
