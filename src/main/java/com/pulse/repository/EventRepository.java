
package com.pulse.repository;

import com.pulse.entity.Event;
import com.pulse.enums.ServiceName;
import com.pulse.enums.EventType;
import com.pulse.repository.projection.ServiceMetricsProjection;
import com.pulse.repository.projection.SeverityCountProjection;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface EventRepository extends
                JpaRepository<Event, Long>,
                JpaSpecificationExecutor<Event> {

        // Existing methods

        Optional<Event> findByEventId(String eventId);

        boolean existsByEventId(String eventId);

        List<Event> findByTraceId(String traceId);

        List<Event> findByServiceNameAndTimestampBetween(
                        ServiceName serviceName,
                        Instant start,
                        Instant end);

        // 1. Aggregate metrics for every service

        @Query("""
                        SELECT
                            e.serviceName AS serviceName,
                            COUNT(e.id) AS totalEvents,
                            SUM(
                                CASE
                                    WHEN e.eventType IN :failureTypes THEN 1
                                    ELSE 0
                                END
                            ) AS failureCount,
                            AVG(e.latencyMs) AS averageLatencyMs
                        FROM Event e
                        WHERE e.timestamp BETWEEN :start AND :end
                        GROUP BY e.serviceName
                        """)
        List<ServiceMetricsProjection> aggregateServiceMetrics(
                        @Param("start") Instant start,
                        @Param("end") Instant end,
                        @Param("failureTypes") Set<EventType> failureTypes);

        // 2. Aggregate metrics for one service

        @Query("""
                        SELECT
                            e.serviceName AS serviceName,
                            COUNT(e.id) AS totalEvents,
                            SUM(
                                CASE
                                    WHEN e.eventType IN :failureTypes THEN 1
                                    ELSE 0
                                END
                            ) AS failureCount,
                            AVG(e.latencyMs) AS averageLatencyMs
                        FROM Event e
                        WHERE e.serviceName = :serviceName
                        AND e.timestamp BETWEEN :start AND :end
                        GROUP BY e.serviceName
                        """)
        Optional<ServiceMetricsProjection> aggregateMetricsForService(
                        @Param("serviceName") ServiceName serviceName,
                        @Param("start") Instant start,
                        @Param("end") Instant end,
                        @Param("failureTypes") Set<EventType> failureTypes);

        // 3. Aggregate events by severity

        @Query("""
                        SELECT
                            e.severity AS severity,
                            COUNT(e.id) AS eventCount
                        FROM Event e
                        WHERE e.timestamp BETWEEN :start AND :end
                        GROUP BY e.severity
                        """)
        List<SeverityCountProjection> aggregateBySeverity(
                        @Param("start") Instant start,
                        @Param("end") Instant end);
}