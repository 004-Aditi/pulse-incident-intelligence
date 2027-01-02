
package com.pulse.dto;

public record SeverityCountResponse(
        String severity,
        long eventCount) {
}
