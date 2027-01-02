
package com.pulse.processing;

import com.pulse.entity.Event;
import com.pulse.enums.EventType;
import com.pulse.enums.Severity;

import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class EventCorrelationPolicy {

    private static final Set<EventType> TIMEOUT_EVENTS = Set.of(
            EventType.REQUEST_TIMEOUT,
            EventType.HIGH_LATENCY);

    public boolean areRelated(Event first, Event second) {

        if (first.getSeverity() == Severity.INFO
                || second.getSeverity() == Severity.INFO) {
            return false;
        }

        if (first.getTraceId().equals(second.getTraceId())) {
            return true;
        }

        if (first.getServiceName() != second.getServiceName()) {
            return false;
        }

        return haveCompatibleTypes(
                first.getEventType(),
                second.getEventType());
    }

    public Set<EventType> getCompatibleEventTypes(EventType eventType) {

        if (TIMEOUT_EVENTS.contains(eventType)) {
            return TIMEOUT_EVENTS;
        }

        if (eventType == EventType.REQUEST_FAILED
                || eventType == EventType.DATABASE_CONNECTION_ERROR) {
            return Set.of(eventType);
        }

        return Set.of();
    }

    private boolean haveCompatibleTypes(
            EventType first,
            EventType second) {

        if (TIMEOUT_EVENTS.contains(first)
                && TIMEOUT_EVENTS.contains(second)) {
            return true;
        }

        return first == second
                && (first == EventType.REQUEST_FAILED
                        || first == EventType.DATABASE_CONNECTION_ERROR);
    }
}
