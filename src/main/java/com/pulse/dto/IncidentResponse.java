
package com.pulse.dto;

import com.pulse.enums.IncidentStatus;
import com.pulse.enums.Severity;

import java.time.Instant;
import java.util.List;

public record IncidentResponse(
        Long id,
        String title,
        Severity severity,
        IncidentStatus status,
        Instant firstSeen,
        Instant lastSeen,
        int eventCount,
        List<IncidentEventResponse> events) {
}
