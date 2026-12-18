package com.traceflow.traceflow.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.traceflow.traceflow.entity.MonitoringEvent;

/**
 * Repositório Spring Data JPA para a entidade {@link MonitoringEvent}.
 */
public interface MonitoringEventRepository
	extends JpaRepository<MonitoringEvent, Long>, JpaSpecificationExecutor<MonitoringEvent> {

	Optional<MonitoringEvent> findByUuid(UUID uuid);

	List<MonitoringEvent> findByVisitorDeviceId(UUID visitorDeviceId);
}
