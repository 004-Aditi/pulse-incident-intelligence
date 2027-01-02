
package com.pulse.entity;

import com.pulse.enums.IncidentStatus;
import com.pulse.enums.Severity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "incidents")
public class Incident {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Severity severity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private IncidentStatus status;

    @Column(nullable = false)
    private Instant firstSeen;

    @Column(nullable = false)
    private Instant lastSeen;

    @ManyToMany
    @JoinTable(name = "incident_events", joinColumns = @JoinColumn(name = "incident_id"), inverseJoinColumns = @JoinColumn(name = "event_id"))
    private Set<Event> events = new LinkedHashSet<>();

    public Incident() {
    }

    public Incident(String title, Severity severity, Instant timestamp) {
        this.title = title;
        this.severity = severity;
        this.status = IncidentStatus.OPEN;
        this.firstSeen = timestamp;
        this.lastSeen = timestamp;
    }

    public void addEvent(Event event) {

        // Prevent duplicate association using the unique event ID.
        boolean alreadyExists = events.stream()
                .anyMatch(existing -> existing.getEventId().equals(event.getEventId()));

        if (alreadyExists) {
            return;
        }

        events.add(event);

        // Handle events arriving out of chronological order.
        if (event.getTimestamp().isBefore(firstSeen)) {
            firstSeen = event.getTimestamp();
        }

        if (event.getTimestamp().isAfter(lastSeen)) {
            lastSeen = event.getTimestamp();
        }

        // Incident severity can only increase.
        if (getSeverityRank(event.getSeverity()) > getSeverityRank(this.severity)) {
            this.severity = event.getSeverity();
        }
    }

    private int getSeverityRank(Severity severity) {

        return switch (severity) {
            case INFO -> 1;
            case WARN -> 2;
            case ERROR -> 3;
            case CRITICAL -> 4;
        };
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public Severity getSeverity() {
        return severity;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public Instant getFirstSeen() {
        return firstSeen;
    }

    public Instant getLastSeen() {
        return lastSeen;
    }

    public Set<Event> getEvents() {
        return events;
    }

    public int getEventCount() {
        return events.size();
    }

    public void setStatus(IncidentStatus status) {
        this.status = status;
    }
}
