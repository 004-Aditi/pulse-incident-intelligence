
package com.pulse.controller;

import com.pulse.dto.IncidentResponse;
import com.pulse.enums.IncidentStatus;
import com.pulse.enums.Severity;
import com.pulse.model.IncidentEvent;
import com.pulse.service.IncidentQueryService;
import com.pulse.simulator.SimulationService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class IncidentController {

    private final SimulationService simulationService;
    private final IncidentQueryService incidentQueryService;

    public IncidentController(
            SimulationService simulationService,
            IncidentQueryService incidentQueryService) {

        this.simulationService = simulationService;
        this.incidentQueryService = incidentQueryService;
    }

    // Existing simulator endpoint
    @GetMapping("/incidents/simulate")
    public List<IncidentEvent> simulateIncidents() {
        return simulationService.generateSimulation();
    }

    // Retrieve all incidents or filter them
    @GetMapping("/v1/incidents")
    public ResponseEntity<List<IncidentResponse>> getIncidents(
            @RequestParam(required = false) IncidentStatus status,
            @RequestParam(required = false) Severity severity) {

        return ResponseEntity.ok(
                incidentQueryService.getIncidents(status, severity));
    }

    // Retrieve a specific incident
    @GetMapping("/v1/incidents/{id}")
    public ResponseEntity<IncidentResponse> getIncidentById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                incidentQueryService.getIncidentById(id));
    }
}
