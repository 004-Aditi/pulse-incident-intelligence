
package com.pulse.simulator;

import com.pulse.model.IncidentEvent;
import com.pulse.enums.ServiceName;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class SimulationService {

    private final EventGenerator eventGenerator;

    // Constructor
    public SimulationService() {
        this.eventGenerator = new EventGenerator();
    }

    // Generate events for all services
    public List<IncidentEvent> generateSimulation() {

        List<IncidentEvent> events = new ArrayList<>();

        // Iterate through all available services
        for (ServiceName serviceName : ServiceName.values()) {

            events.add(eventGenerator.generateSuccessEvent(serviceName));

            events.add(eventGenerator.generateFailureEvent(serviceName));

            events.add(eventGenerator.generateTimeoutEvent(serviceName));

            events.add(eventGenerator.generateHighLatencyEvent(serviceName));

            events.add(eventGenerator.generateDatabaseErrorEvent(serviceName));
        }

        return events;
    }
}
