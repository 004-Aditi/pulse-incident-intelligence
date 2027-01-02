
package com.pulse.processing;

import com.pulse.entity.Event;
import com.pulse.enums.EventType;
import com.pulse.repository.EventRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class EventCorrelationService {

    private final EventRepository eventRepository;
    private final EventCorrelationPolicy correlationPolicy;
    private final Duration correlationWindow;

    public EventCorrelationService(
            EventRepository eventRepository,
            EventCorrelationPolicy correlationPolicy,
            @Value("${app.incident.correlation-window-minutes:2}") long correlationWindowMinutes) {

        this.eventRepository = eventRepository;
        this.correlationPolicy = correlationPolicy;
        this.correlationWindow = Duration.ofMinutes(correlationWindowMinutes);
    }

    public Set<EventType> getCompatibleEventTypes(EventType eventType) {
        return correlationPolicy.getCompatibleEventTypes(eventType);
    }

    public List<Event> findRelatedEvents(Event event) {

        Instant windowStart = event.getTimestamp()
                .minus(correlationWindow);

        Instant windowEnd = event.getTimestamp()
                .plus(correlationWindow);

        List<Event> timeRelatedEvents = eventRepository.findByServiceNameAndTimestampBetween(
                event.getServiceName(),
                windowStart,
                windowEnd);

        Map<String, Event> relatedEvents = new LinkedHashMap<>();

        for (Event candidate : timeRelatedEvents) {

            if (correlationPolicy.areRelated(event, candidate)) {
                relatedEvents.put(candidate.getEventId(), candidate);
            }
        }

        return List.copyOf(relatedEvents.values());
    }
}
