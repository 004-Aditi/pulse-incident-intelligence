
package com.pulse.repository;

import com.pulse.entity.Event;
import com.pulse.enums.ServiceName;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface EventRepository extends
        JpaRepository<Event, Long>,
        JpaSpecificationExecutor<Event> {

    Optional<Event> findByEventId(String eventId);

    boolean existsByEventId(String eventId);

    List<Event> findByTraceId(String traceId);

    List<Event> findByServiceNameAndTimestampBetween(
            ServiceName serviceName,
            Instant start,
            Instant end);
}
