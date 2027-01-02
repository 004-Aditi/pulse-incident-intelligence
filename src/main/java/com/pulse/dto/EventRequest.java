
package com.pulse.dto;

import com.pulse.enums.EventType;
import com.pulse.enums.Severity;
import com.pulse.enums.ServiceName;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public record EventRequest(

                @NotBlank(message = "Event ID cannot be empty") String eventId,

                @NotNull(message = "Service name is required") ServiceName serviceName,

                @NotNull(message = "Event type is required") EventType eventType,

                @NotNull(message = "Severity is required") Severity severity,

                @NotNull(message = "Timestamp is required") Instant timestamp,

                @NotBlank(message = "Trace ID cannot be empty") String traceId,

                @NotBlank(message = "Message cannot be empty") @Size(max = 2000, message = "Message cannot exceed 2000 characters") String message,

                @PositiveOrZero(message = "Latency cannot be negative") long latencyMs

) {
}
