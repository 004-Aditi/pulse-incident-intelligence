package com.pulse.repository.projection;

public interface SeverityCountProjection {

    String getSeverity();

    Long getEventCount();
}