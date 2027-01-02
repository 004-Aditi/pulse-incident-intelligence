
package com.pulse.analytics;

import com.pulse.dto.ServiceMetricsResponse;
import com.pulse.enums.EventType;
import com.pulse.enums.ServiceName;
import com.pulse.repository.EventRepository;
import com.pulse.repository.projection.ServiceMetricsProjection;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import com.pulse.dto.SeverityCountResponse;
import com.pulse.repository.projection.SeverityCountProjection;

@Service
@Transactional(readOnly = true)
public class ServiceAnalyticsService {

        private static final Set<EventType> FAILURE_TYPES = Set.of(
                        EventType.REQUEST_FAILED,
                        EventType.REQUEST_TIMEOUT,
                        EventType.DATABASE_CONNECTION_ERROR);

        private final EventRepository eventRepository;

        public ServiceAnalyticsService(EventRepository eventRepository) {
                this.eventRepository = eventRepository;
        }

        public List<ServiceMetricsResponse> getAllServiceMetrics(
                        int windowMinutes) {

                validateWindow(windowMinutes);

                Instant end = Instant.now();
                Instant start = end.minus(Duration.ofMinutes(windowMinutes));

                return eventRepository.aggregateServiceMetrics(
                                start,
                                end,
                                FAILURE_TYPES)
                                .stream()
                                .map(result -> toResponse(result, windowMinutes))
                                .toList();
        }

        public ServiceMetricsResponse getServiceMetrics(
                        ServiceName serviceName,
                        int windowMinutes) {

                validateWindow(windowMinutes);

                Instant end = Instant.now();
                Instant start = end.minus(Duration.ofMinutes(windowMinutes));

                return eventRepository.aggregateMetricsForService(
                                serviceName,
                                start,
                                end,
                                FAILURE_TYPES)
                                .map(result -> toResponse(result, windowMinutes))
                                .orElseGet(() -> new ServiceMetricsResponse(
                                                serviceName.name(),
                                                windowMinutes + " minutes",
                                                0,
                                                0,
                                                0.0,
                                                0.0));
        }

        private ServiceMetricsResponse toResponse(
                        ServiceMetricsProjection result,
                        int windowMinutes) {

                long totalEvents = result.getTotalEvents();
                long failureCount = result.getFailureCount() == null
                                ? 0
                                : result.getFailureCount();

                double failurePercentage = totalEvents == 0
                                ? 0.0
                                : (failureCount * 100.0) / totalEvents;

                double averageLatency = result.getAverageLatencyMs() == null
                                ? 0.0
                                : result.getAverageLatencyMs();

                return new ServiceMetricsResponse(
                                result.getServiceName(),
                                windowMinutes + " minutes",
                                totalEvents,
                                failureCount,
                                Math.round(failurePercentage * 100.0) / 100.0,
                                Math.round(averageLatency * 100.0) / 100.0);
        }

        public List<ServiceMetricsResponse> getHighErrorRateServices(
                        int windowMinutes,
                        double thresholdPercentage,
                        long minimumEvents) {

                if (thresholdPercentage < 0 || thresholdPercentage > 100) {
                        throw new IllegalArgumentException(
                                        "Threshold must be between 0 and 100");
                }

                if (minimumEvents <= 0) {
                        throw new IllegalArgumentException(
                                        "Minimum events must be greater than 0");
                }

                return getAllServiceMetrics(windowMinutes)
                                .stream()
                                .filter(metrics -> metrics.totalEvents() >= minimumEvents)
                                .filter(metrics -> metrics.failurePercentage() >= thresholdPercentage)
                                .toList();
        }

        private void validateWindow(int windowMinutes) {
                if (windowMinutes <= 0 || windowMinutes > 1440) {
                        throw new IllegalArgumentException(
                                        "Window must be between 1 and 1440 minutes");
                }
        }

        public List<SeverityCountResponse> getSeverityCounts(
                        int windowMinutes) {

                validateWindow(windowMinutes);

                Instant end = Instant.now();
                Instant start = end.minus(Duration.ofMinutes(windowMinutes));

                return eventRepository.aggregateBySeverity(start, end)
                                .stream()
                                .map(result -> new SeverityCountResponse(
                                                result.getSeverity(),
                                                result.getEventCount()))
                                .toList();
        }
}