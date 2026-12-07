package com.traceflow.traceflow.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.traceflow.traceflow.entity.VisitorDevice;

/**
 * Repositório Spring Data JPA para a entidade {@link VisitorDevice}.
 */
public interface VisitorDeviceRepository extends JpaRepository<VisitorDevice, Long> {

	Optional<VisitorDevice> findByUuid(UUID uuid);

	Optional<VisitorDevice> findByDeviceToken(String deviceToken);

	List<VisitorDevice> findByFingerprintHash(String fingerprintHash);
}
