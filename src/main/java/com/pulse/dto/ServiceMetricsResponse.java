
package com.pulse.dto;

public record ServiceMetricsResponse(
        String service,
        String window,
        long totalEvents,
        long failureCount,
        double failurePercentage,
        double averageLatencyMs) {
}