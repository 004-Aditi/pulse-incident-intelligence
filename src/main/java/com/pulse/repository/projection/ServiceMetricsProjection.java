package com.pulse.repository.projection;

public interface ServiceMetricsProjection {

    String getServiceName();

    Long getTotalEvents();

    Long getFailureCount();

    Double getAverageLatencyMs();
}