
package com.pulse.processing;

import com.pulse.entity.Event;
import com.pulse.enums.EventType;
import com.pulse.repository.EventRepository;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class EventCorrelationService {

    private static final Duration CORRELATION_WINDOW = Duration.ofMinutes(2);

    private final EventRepository eventRepository;
    private final EventCorrelationPolicy correlationPolicy;

    public EventCorrelationService(
            EventRepository eventRepository,
            EventCorrelationPolicy correlationPolicy) {

        this.eventRepository = eventRepository;
        this.correlationPolicy = correlationPolicy;
    }

    public Set<EventType> getCompatibleEventTypes(EventType eventType) {
        return correlationPolicy.getCompatibleEventTypes(eventType);
    }

    public List<Event> findRelatedEvents(Event event) {

        Instant windowStart = event.getTimestamp()
                .minus(CORRELATION_WINDOW);

        List<Event> traceRelatedEvents = eventRepository.findByTraceId(event.getTraceId());

        List<Event> timeRelatedEvents = eventRepository.findByServiceNameAndTimestampBetween(
                event.getServiceName(),
                windowStart,
                event.getTimestamp());

        Map<String, Event> relatedEvents = new LinkedHashMap<>();

        for (Event candidate : traceRelatedEvents) {

            if (correlationPolicy.areRelated(event, candidate)) {
                relatedEvents.put(candidate.getEventId(), candidate);
            }
        }

        for (Event candidate : timeRelatedEvents) {

            if (correlationPolicy.areRelated(event, candidate)) {
                relatedEvents.put(candidate.getEventId(), candidate);
            }
        }

        return List.copyOf(relatedEvents.values());
    }
}
