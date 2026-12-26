package com.pulse.repository;

import com.pulse.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface EventRepository extends
        JpaRepository<Event, Long>,
        JpaSpecificationExecutor<Event> {

    Optional<Event> findByEventId(String eventId);

    boolean existsByEventId(String eventId);
}