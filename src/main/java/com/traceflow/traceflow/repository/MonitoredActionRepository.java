package com.traceflow.traceflow.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.traceflow.traceflow.entity.MonitoredAction;

public interface MonitoredActionRepository extends JpaRepository<MonitoredAction, Long> {

	Optional<MonitoredAction> findByUuid(UUID uuid);

	Page<MonitoredAction> findByApiKeyIdOrderByCreatedAtDesc(UUID apiKeyId, Pageable pageable);

	Page<MonitoredAction> findAllByOrderByCreatedAtDesc(Pageable pageable);

	List<MonitoredAction> findByApiKeyIdAndActiveTrueOrderByCreatedAtAsc(UUID apiKeyId);
}
