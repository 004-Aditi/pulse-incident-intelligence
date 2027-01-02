package com.pulse.service;

import com.pulse.dto.EventRequest;
import com.pulse.entity.Event;
import com.pulse.enums.ServiceName;
import com.pulse.enums.Severity;
import com.pulse.exception.DuplicateEventException;
import com.pulse.exception.EventNotFoundException;
import com.pulse.repository.EventRepository;
import com.pulse.specification.EventSpecification;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import com.pulse.kafka.EventProducer;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final EventProducer eventProducer;

    public EventService(
            EventRepository eventRepository,
            EventProducer eventProducer) {

        this.eventRepository = eventRepository;
        this.eventProducer = eventProducer;
    }

    // Ingest and persist a new event
    public Event ingestEvent(EventRequest request) {

        if (eventRepository.existsByEventId(request.eventId())) {
            throw new DuplicateEventException(
                    "Event with ID " + request.eventId() + " already exists");
        }

        Event event = new Event();

        event.setEventId(request.eventId());
        event.setServiceName(request.serviceName());
        event.setEventType(request.eventType());
        event.setSeverity(request.severity());
        event.setTimestamp(request.timestamp());
        event.setTraceId(request.traceId());
        event.setMessage(request.message());
        event.setLatencyMs(request.latencyMs());

        Event savedEvent = eventRepository.save(event);

        eventProducer.publishEvent(savedEvent);

        return savedEvent;
    }

    // Retrieve an event using its unique event ID
    public Event getEventByEventId(String eventId) {

        return eventRepository.findByEventId(eventId)
                .orElseThrow(() -> new EventNotFoundException(
                        "Event with ID " + eventId + " not found"));
    }

    // Retrieve all events
    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    // Dynamically filter events using JPA Specifications
    public List<Event> filterEvents(
            ServiceName serviceName,
            Severity severity,
            Instant startTime,
            Instant endTime) {

        Specification<Event> spec = (root, query, criteriaBuilder) -> criteriaBuilder.conjunction();

        if (serviceName != null) {
            spec = spec.and(
                    EventSpecification.hasServiceName(serviceName));
        }

        if (severity != null) {
            spec = spec.and(
                    EventSpecification.hasSeverity(severity));
        }

        if (startTime != null) {
            spec = spec.and(
                    EventSpecification.hasTimestampAfterOrEqual(startTime));
        }

        if (endTime != null) {
            spec = spec.and(
                    EventSpecification.hasTimestampBeforeOrEqual(endTime));
        }

        return eventRepository.findAll(spec);
    }
}