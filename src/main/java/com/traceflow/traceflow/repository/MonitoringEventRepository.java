package com.traceflow.traceflow.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.traceflow.traceflow.entity.MonitoringEvent;

/**
 * Repositório Spring Data JPA para a entidade {@link MonitoringEvent}.
 */
public interface MonitoringEventRepository
	extends JpaRepository<MonitoringEvent, Long>, JpaSpecificationExecutor<MonitoringEvent> {

	Optional<MonitoringEvent> findByUuid(UUID uuid);

	List<MonitoringEvent> findByVisitorDeviceId(UUID visitorDeviceId);

	@Query("""
		SELECT COUNT(e)
		FROM MonitoringEvent e
		WHERE (CAST(:startDate AS timestamp) IS NULL OR e.createdAt >= :startDate)
		  AND (CAST(:endDate AS timestamp) IS NULL OR e.createdAt <= :endDate)
		""")
	long countByPeriod(@Param("startDate") Instant startDate, @Param("endDate") Instant endDate);

	@Query("""
		SELECT COUNT(DISTINCT e.visitorDeviceId)
		FROM MonitoringEvent e
		WHERE (CAST(:startDate AS timestamp) IS NULL OR e.createdAt >= :startDate)
		  AND (CAST(:endDate AS timestamp) IS NULL OR e.createdAt <= :endDate)
		""")
	long countDistinctDevicesByPeriod(@Param("startDate") Instant startDate, @Param("endDate") Instant endDate);

	@Query("""
		SELECT COUNT(DISTINCT e.sessionId)
		FROM MonitoringEvent e
		WHERE e.sessionId IS NOT NULL
		  AND (CAST(:startDate AS timestamp) IS NULL OR e.createdAt >= :startDate)
		  AND (CAST(:endDate AS timestamp) IS NULL OR e.createdAt <= :endDate)
		""")
	long countDistinctSessionsByPeriod(@Param("startDate") Instant startDate, @Param("endDate") Instant endDate);

	@Query("""
		SELECT e.eventType, COUNT(e)
		FROM MonitoringEvent e
		WHERE (CAST(:startDate AS timestamp) IS NULL OR e.createdAt >= :startDate)
		  AND (CAST(:endDate AS timestamp) IS NULL OR e.createdAt <= :endDate)
		GROUP BY e.eventType
		ORDER BY COUNT(e) DESC
		""")
	List<Object[]> countGroupedByEventType(@Param("startDate") Instant startDate, @Param("endDate") Instant endDate);

	@Query("""
		SELECT e.pageUrl, COUNT(e)
		FROM MonitoringEvent e
		WHERE e.pageUrl IS NOT NULL
		  AND (CAST(:startDate AS timestamp) IS NULL OR e.createdAt >= :startDate)
		  AND (CAST(:endDate AS timestamp) IS NULL OR e.createdAt <= :endDate)
		GROUP BY e.pageUrl
		ORDER BY COUNT(e) DESC
		""")
	List<Object[]> findTopPagesByPeriod(
		@Param("startDate") Instant startDate,
		@Param("endDate") Instant endDate,
		Pageable pageable
	);
}
