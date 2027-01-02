
package com.pulse.processing;

import com.pulse.entity.Event;
import com.pulse.entity.Incident;
import org.springframework.stereotype.Service;

@Service
public class EventProcessingService {

    private final IncidentDetectionService incidentDetectionService;

    public EventProcessingService(
            IncidentDetectionService incidentDetectionService) {
        this.incidentDetectionService = incidentDetectionService;
    }

    public void processEvent(Event event) {

        String priority = classifyEvent(event);

        System.out.println(
                "EVENT PROCESSED | " +
                        event.getEventId() +
                        " | Priority: " + priority);

        Incident incident = incidentDetectionService.detectOrUpdateIncident(event);

        if (incident != null) {

            System.out.println(
                    "INCIDENT DETECTED | ID: " +
                            incident.getId() +
                            " | Severity: " +
                            incident.getSeverity() +
                            " | Related events: " +
                            incident.getEventCount());
        }
    }

    private String classifyEvent(Event event) {

        return switch (event.getSeverity()) {
            case CRITICAL -> "CRITICAL";
            case ERROR -> "HIGH";
            case WARN -> "MEDIUM";
            case INFO -> "LOW";
        };
    }
}
