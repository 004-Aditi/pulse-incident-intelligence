
package com.pulse.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

        @ExceptionHandler(DuplicateEventException.class)
        public ResponseEntity<Map<String, Object>> handleDuplicateEvent(
                        DuplicateEventException ex) {

                Map<String, Object> errorResponse = Map.of(
                                "timestamp", Instant.now(),
                                "status", 409,
                                "error", "Conflict",
                                "message", ex.getMessage());

                return ResponseEntity
                                .status(HttpStatus.CONFLICT)
                                .body(errorResponse);
        }

        @ExceptionHandler(EventNotFoundException.class)
        public ResponseEntity<Map<String, Object>> handleEventNotFound(
                        EventNotFoundException ex) {

                Map<String, Object> errorResponse = Map.of(
                                "timestamp", Instant.now(),
                                "status", 404,
                                "error", "Not Found",
                                "message", ex.getMessage());

                return ResponseEntity
                                .status(HttpStatus.NOT_FOUND)
                                .body(errorResponse);
        }

        @ExceptionHandler(IncidentNotFoundException.class)
        public ResponseEntity<Map<String, Object>> handleIncidentNotFound(
                        IncidentNotFoundException ex) {

                Map<String, Object> errorResponse = Map.of(
                                "timestamp", Instant.now(),
                                "status", 404,
                                "error", "Not Found",
                                "message", ex.getMessage());

                return ResponseEntity
                                .status(HttpStatus.NOT_FOUND)
                                .body(errorResponse);
        }
}
