
package com.pulse.controller;

import com.pulse.analytics.ServiceAnalyticsService;
import com.pulse.dto.ServiceMetricsResponse;
import com.pulse.dto.SeverityCountResponse;
import com.pulse.enums.ServiceName;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/analytics")
public class AnalyticsController {

        private final ServiceAnalyticsService analyticsService;

        public AnalyticsController(
                        ServiceAnalyticsService analyticsService) {
                this.analyticsService = analyticsService;
        }

        // Metrics for all services
        @GetMapping("/services")
        public ResponseEntity<List<ServiceMetricsResponse>> getAllServiceMetrics(
                        @RequestParam(defaultValue = "5") int windowMinutes) {

                return ResponseEntity.ok(
                                analyticsService.getAllServiceMetrics(windowMinutes));
        }

        // Metrics for one service
        @GetMapping("/services/{serviceName}")
        public ResponseEntity<ServiceMetricsResponse> getServiceMetrics(
                        @PathVariable ServiceName serviceName,
                        @RequestParam(defaultValue = "5") int windowMinutes) {

                return ResponseEntity.ok(
                                analyticsService.getServiceMetrics(
                                                serviceName,
                                                windowMinutes));
        }

        // Events grouped by severity
        @GetMapping("/severity")
        public ResponseEntity<List<SeverityCountResponse>> getSeverityCounts(
                        @RequestParam(defaultValue = "5") int windowMinutes) {

                return ResponseEntity.ok(
                                analyticsService.getSeverityCounts(windowMinutes));
        }

        // Services with unusually high failure rates
        @GetMapping("/high-error-rate")
        public ResponseEntity<List<ServiceMetricsResponse>> getHighErrorRateServices(
                        @RequestParam(defaultValue = "5") int windowMinutes,
                        @RequestParam(defaultValue = "50") double thresholdPercentage,
                        @RequestParam(defaultValue = "10") long minimumEvents) {

                return ResponseEntity.ok(
                                analyticsService.getHighErrorRateServices(
                                                windowMinutes,
                                                thresholdPercentage,
                                                minimumEvents));
        }
}
