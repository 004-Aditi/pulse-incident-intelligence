
package com.pulse.service;

import com.pulse.dto.IncidentEventResponse;
import com.pulse.dto.IncidentResponse;
import com.pulse.entity.Incident;
import com.pulse.enums.IncidentStatus;
import com.pulse.enums.Severity;
import com.pulse.repository.IncidentRepository;
import com.pulse.exception.IncidentNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class IncidentQueryService {

    private final IncidentRepository incidentRepository;

    public IncidentQueryService(IncidentRepository incidentRepository) {
        this.incidentRepository = incidentRepository;
    }

    public List<IncidentResponse> getIncidents(
            IncidentStatus status,
            Severity severity) {

        return incidentRepository
                .findIncidentsByFilters(status, severity)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public IncidentResponse getIncidentById(Long id) {

        Incident incident = incidentRepository.findById(id)
                .orElseThrow(() -> new IncidentNotFoundException(id));

        return toResponse(incident);
    }

    private IncidentResponse toResponse(Incident incident) {

        List<IncidentEventResponse> events = incident.getEvents()
                .stream()
                .map(event -> new IncidentEventResponse(
                        event.getEventId(),
                        event.getServiceName(),
                        event.getEventType(),
                        event.getSeverity(),
                        event.getTimestamp(),
                        event.getTraceId(),
                        event.getMessage(),
                        event.getLatencyMs()))
                .toList();

        return new IncidentResponse(
                incident.getId(),
                incident.getTitle(),
                incident.getSeverity(),
                incident.getStatus(),
                incident.getFirstSeen(),
                incident.getLastSeen(),
                events.size(),
                events);
    }
}
