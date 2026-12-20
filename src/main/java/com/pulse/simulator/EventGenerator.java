
package com.pulse.simulator;

import com.pulse.model.IncidentEvent;
import com.pulse.enums.ServiceName;
import com.pulse.enums.EventType;
import com.pulse.enums.Severity;

import java.time.Instant;
import java.util.UUID;

public class EventGenerator {

    // 1. Successful request
    public IncidentEvent generateSuccessEvent(ServiceName serviceName) {

        String eventId = UUID.randomUUID().toString();
        String traceId = UUID.randomUUID().toString();

        Instant timestamp = Instant.now();
        long latencyMs = 120;

        return new IncidentEvent(
                eventId,
                serviceName,
                EventType.REQUEST_SUCCESS,
                Severity.INFO,
                timestamp,
                traceId,
                serviceName + " request completed successfully",
                latencyMs);
    }

    // 2. Failed request
    public IncidentEvent generateFailureEvent(ServiceName serviceName) {

        String eventId = UUID.randomUUID().toString();
        String traceId = UUID.randomUUID().toString();

        Instant timestamp = Instant.now();
        long latencyMs = 250;

        return new IncidentEvent(
                eventId,
                serviceName,
                EventType.REQUEST_FAILED,
                Severity.ERROR,
                timestamp,
                traceId,
                serviceName + " request failed",
                latencyMs);
    }

    // 3. Request timeout
    public IncidentEvent generateTimeoutEvent(ServiceName serviceName) {

        String eventId = UUID.randomUUID().toString();
        String traceId = UUID.randomUUID().toString();

        Instant timestamp = Instant.now();
        long latencyMs = 5000;

        return new IncidentEvent(
                eventId,
                serviceName,
                EventType.REQUEST_TIMEOUT,
                Severity.ERROR,
                timestamp,
                traceId,
                serviceName + " request timed out",
                latencyMs);
    }

    // 4. High latency request
    public IncidentEvent generateHighLatencyEvent(ServiceName serviceName) {

        String eventId = UUID.randomUUID().toString();
        String traceId = UUID.randomUUID().toString();

        Instant timestamp = Instant.now();
        long latencyMs = 3000;

        return new IncidentEvent(
                eventId,
                serviceName,
                EventType.HIGH_LATENCY,
                Severity.WARN,
                timestamp,
                traceId,
                serviceName + " request completed with high latency",
                latencyMs);
    }

    // 5. Database connection error
    public IncidentEvent generateDatabaseErrorEvent(ServiceName serviceName) {

        String eventId = UUID.randomUUID().toString();
        String traceId = UUID.randomUUID().toString();

        Instant timestamp = Instant.now();
        long latencyMs = 2000;

        return new IncidentEvent(
                eventId,
                serviceName,
                EventType.DATABASE_CONNECTION_ERROR,
                Severity.CRITICAL,
                timestamp,
                traceId,
                serviceName + " database connection failed",
                latencyMs);
    }
}
