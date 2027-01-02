
package com.pulse.repository;

import com.pulse.entity.Incident;
import com.pulse.enums.IncidentStatus;
import com.pulse.enums.ServiceName;
import com.pulse.enums.Severity;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface IncidentRepository
                extends JpaRepository<Incident, Long> {

        @Query("""
                        SELECT DISTINCT i
                        FROM Incident i
                        JOIN i.events e
                        WHERE i.status <> :resolved
                        AND e.serviceName = :serviceName
                        AND e.eventType IN :compatibleTypes
                        AND e.timestamp BETWEEN :windowStart AND :windowEnd
                        AND e.severity <> :infoSeverity
                        ORDER BY i.lastSeen DESC
                        """)
        List<Incident> findActiveMatchingIncidents(
                        @Param("serviceName") ServiceName serviceName,
                        @Param("compatibleTypes") java.util.Set<com.pulse.enums.EventType> compatibleTypes,
                        @Param("windowStart") Instant windowStart,
                        @Param("windowEnd") Instant windowEnd,
                        @Param("resolved") IncidentStatus resolved,
                        @Param("infoSeverity") Severity infoSeverity);

        @Query("""
                        SELECT DISTINCT i
                        FROM Incident i
                        LEFT JOIN FETCH i.events
                        WHERE (:status IS NULL OR i.status = :status)
                        AND (:severity IS NULL OR i.severity = :severity)
                        ORDER BY i.lastSeen DESC
                        """)
        List<Incident> findIncidentsByFilters(
                        @Param("status") IncidentStatus status,
                        @Param("severity") Severity severity);
}
