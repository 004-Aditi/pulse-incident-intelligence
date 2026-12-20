
package com.pulse.simulator;

import com.pulse.enums.EventType;
import com.pulse.enums.ServiceName;
import com.pulse.model.IncidentEvent;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SimulationServiceTest {

    @Test
    void shouldGenerate20Events() {

        // Arrange
        SimulationService simulationService = new SimulationService();

        // Act
        List<IncidentEvent> events = simulationService.generateSimulation();

        // Assert
        assertEquals(20, events.size());
    }

    @Test
    void shouldGenerateEventsForAllServices() {

        // Arrange
        SimulationService simulationService = new SimulationService();

        // Act
        List<IncidentEvent> events = simulationService.generateSimulation();

        // Assert
        for (ServiceName serviceName : ServiceName.values()) {

            long count = events.stream()
                    .filter(event -> event.serviceName() == serviceName)
                    .count();

            assertEquals(5, count,
                    "Each service should have exactly 5 events");
        }
    }

    @Test
    void shouldGenerateUniqueEventIds() {

        // Arrange
        SimulationService simulationService = new SimulationService();

        // Act
        List<IncidentEvent> events = simulationService.generateSimulation();

        HashSet<String> eventIds = new HashSet<>();

        for (IncidentEvent event : events) {
            eventIds.add(event.eventId());
        }

        // Assert
        assertEquals(events.size(), eventIds.size(),
                "Every event should have a unique ID");
    }

    @Test
    void shouldGenerateAllEventTypes() {

        // Arrange
        SimulationService simulationService = new SimulationService();

        Set<EventType> expectedEventTypes = Set.of(
                EventType.REQUEST_SUCCESS,
                EventType.REQUEST_FAILED,
                EventType.REQUEST_TIMEOUT,
                EventType.HIGH_LATENCY,
                EventType.DATABASE_CONNECTION_ERROR
        );

        // Act
        List<IncidentEvent> events = simulationService.generateSimulation();

        // Assert
        for (ServiceName serviceName : ServiceName.values()) {

            Set<EventType> actualEventTypes = events.stream()
                    .filter(event -> event.serviceName() == serviceName)
                    .map(IncidentEvent::eventType)
                    .collect(Collectors.toSet());

            assertEquals(expectedEventTypes, actualEventTypes,
                    "Incorrect event types generated for " + serviceName);
        }
    }
}
