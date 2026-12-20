
package com.pulse.controller;

import com.pulse.model.IncidentEvent;
import com.pulse.simulator.SimulationService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/incidents")
public class IncidentController {

    private final SimulationService simulationService;

    // Constructor Injection
    public IncidentController(SimulationService simulationService) {
        this.simulationService = simulationService;
    }

    @GetMapping("/simulate")
    public List<IncidentEvent> simulateIncidents() {
        return simulationService.generateSimulation();
    }
}
