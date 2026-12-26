
package com.pulse.specification;

import com.pulse.entity.Event;
import com.pulse.enums.ServiceName;
import com.pulse.enums.Severity;

import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;

public class EventSpecification {

    public static Specification<Event> hasServiceName(
            ServiceName serviceName) {

        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(
                root.get("serviceName"),
                serviceName);
    }

    public static Specification<Event> hasSeverity(
            Severity severity) {

        return (root, query, criteriaBuilder) -> criteriaBuilder.equal(
                root.get("severity"),
                severity);
    }

    public static Specification<Event> hasTimestampAfterOrEqual(
            Instant startTime) {

        return (root, query, criteriaBuilder) -> criteriaBuilder.greaterThanOrEqualTo(
                root.get("timestamp"),
                startTime);
    }

    public static Specification<Event> hasTimestampBeforeOrEqual(
            Instant endTime) {

        return (root, query, criteriaBuilder) -> criteriaBuilder.lessThanOrEqualTo(
                root.get("timestamp"),
                endTime);
    }
}
