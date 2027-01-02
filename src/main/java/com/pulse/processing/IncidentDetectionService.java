
package com.pulse.processing;

import com.pulse.entity.Event;
import com.pulse.entity.Incident;
import com.pulse.enums.IncidentStatus;
import com.pulse.enums.Severity;
import com.pulse.notification.OnCallEngineer;
import com.pulse.notification.NotificationService;
import com.pulse.repository.EventRepository;
import com.pulse.repository.IncidentRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;

@Service
public class IncidentDetectionService {

        private static final Duration CORRELATION_WINDOW = Duration.ofMinutes(2);

        private final EventCorrelationService correlationService;
        private final IncidentRepository incidentRepository;
        private final EventRepository eventRepository;
        private final NotificationService notificationService;
        private final String onCallEmail;

        public IncidentDetectionService(
                        EventCorrelationService correlationService,
                        IncidentRepository incidentRepository,
                        EventRepository eventRepository,
                        NotificationService notificationService,
                        @Value("${app.notification.on-call-email}") String onCallEmail) {

                this.correlationService = correlationService;
                this.incidentRepository = incidentRepository;
                this.eventRepository = eventRepository;
                this.notificationService = notificationService;
                this.onCallEmail = onCallEmail;

                System.out.println(
                                "ON-CALL EMAIL CONFIGURED: " +
                                                (onCallEmail != null && !onCallEmail.isBlank()));
        }

        @Transactional
        public Incident detectOrUpdateIncident(Event incomingEvent) {

                if (incomingEvent.getSeverity() == Severity.INFO) {
                        return null;
                }

                Event event = eventRepository
                                .findByEventId(incomingEvent.getEventId())
                                .orElse(incomingEvent);

                List<Event> relatedEvents = correlationService.findRelatedEvents(event);

                Instant windowStart = event.getTimestamp().minus(CORRELATION_WINDOW);

                Instant windowEnd = event.getTimestamp().plus(CORRELATION_WINDOW);

                Set<com.pulse.enums.EventType> compatibleTypes = correlationService.getCompatibleEventTypes(
                                event.getEventType());

                List<Incident> matchingIncidents = incidentRepository.findActiveMatchingIncidents(
                                event.getTraceId(),
                                event.getServiceName(),
                                compatibleTypes,
                                windowStart,
                                windowEnd,
                                IncidentStatus.RESOLVED,
                                Severity.INFO);

                Incident incident;
                boolean isNewIncident = matchingIncidents.isEmpty();

                if (isNewIncident) {

                        incident = new Incident(
                                        event.getServiceName() + " service incident",
                                        event.getSeverity(),
                                        event.getTimestamp());

                        System.out.println("CREATING NEW INCIDENT");

                } else {

                        incident = matchingIncidents.get(0);

                        System.out.println(
                                        "UPDATING EXISTING INCIDENT | " + incident.getId());
                }

                boolean wasCritical = !isNewIncident
                                && incident.getSeverity() == Severity.CRITICAL;

                for (Event relatedEvent : relatedEvents) {
                        incident.addEvent(relatedEvent);
                }

                incident.addEvent(event);

                boolean becameCritical = !wasCritical
                                && incident.getSeverity() == Severity.CRITICAL;

                Incident savedIncident = incidentRepository.save(incident);

                if (becameCritical) {

                        OnCallEngineer engineer = new OnCallEngineer(
                                        "Pulse On-Call Engineer",
                                        onCallEmail);

                        try {
                                notificationService.notifyOnCallEngineer(
                                                savedIncident,
                                                engineer);

                                System.out.println(
                                                "CRITICAL INCIDENT EMAIL SENT | "
                                                                + savedIncident.getId());

                        } catch (Exception ex) {

                                System.err.println(
                                                "FAILED TO SEND INCIDENT EMAIL | "
                                                                + savedIncident.getId()
                                                                + " | " + ex.getMessage());
                        }
                }

                return savedIncident;
        }
}
