
package com.pulse.dto;

import com.pulse.enums.EventType;
import com.pulse.enums.ServiceName;
import com.pulse.enums.Severity;

import java.time.Instant;

public record IncidentEventResponse(
        String eventId,
        ServiceName serviceName,
        EventType eventType,
        Severity severity,
        Instant timestamp,
        String traceId,
        String message,
        long latencyMs) {
}
